import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class VehicleRentalWeb {

    private static final String PAGE = """
            <!doctype html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1">
              <title>Driveway | Vehicle rentals</title>
              <style>
                :root{font-family:Inter,Segoe UI,Arial,sans-serif;color:#14251e;background:#f4f6f2}
                *{box-sizing:border-box}body{margin:0}header{background:#123d2e;color:white;padding:28px max(24px,calc((100% - 1120px)/2))}
                header p{margin:5px 0 0;color:#c2d7cd}h1{font-size:25px;margin:0}main{max-width:1120px;margin:32px auto;padding:0 24px}
                .intro{display:flex;justify-content:space-between;align-items:end;gap:16px;margin-bottom:22px}
                .intro h2{margin:0 0 6px;font-size:24px}.muted{color:#64736c;font-size:14px}
                .layout{display:grid;grid-template-columns:1fr 330px;gap:22px;align-items:start}
                .vehicles{display:grid;grid-template-columns:repeat(auto-fit,minmax(230px,1fr));gap:15px}
                .card,.panel{background:white;border:1px solid #e1e8e2;border-radius:14px;padding:20px;box-shadow:0 4px 16px #163a2510}
                .card-top{display:flex;justify-content:space-between;align-items:center}.type{font-size:12px;letter-spacing:.08em;text-transform:uppercase;color:#557465;font-weight:700}
                .badge{font-size:12px;border-radius:99px;background:#e6f4ea;color:#216b3b;padding:6px 9px}.badge.busy{background:#f3eeee;color:#865454}
                .card h3{margin:17px 0 5px;font-size:19px}.id{font-size:12px;color:#7c8982}.feature{margin:17px 0;color:#58675f;font-size:14px}
                .price{font-size:20px;font-weight:700;margin-bottom:16px}.price small{font-size:13px;font-weight:400;color:#64736c}
                button{font:inherit;border:0;border-radius:8px;background:#176b49;color:white;padding:11px 15px;cursor:pointer;font-weight:650}
                button:hover{background:#10583b}button:disabled{background:#aab8b0;cursor:not-allowed}.panel h2{font-size:18px;margin:0 0 16px}
                label{display:block;font-size:13px;font-weight:600;margin:12px 0 6px}input{width:100%;padding:10px 11px;border:1px solid #d5dfd8;border-radius:8px;font:inherit}
                .panel button{width:100%;margin-top:16px}.message{min-height:20px;margin-top:12px;font-size:13px}.error{color:#b53333}.success{color:#207344}
                .receipt{margin-top:18px;padding:16px;border:1px solid #b9ddc5;border-radius:10px;background:#f0f8f2}
                .receipt h3{margin:0 0 12px;color:#176b49;font-size:16px}.receipt-line{display:flex;justify-content:space-between;gap:12px;padding:6px 0;font-size:13px}
                .receipt-total{margin-top:8px;padding-top:12px;border-top:1px solid #cfe3d4;font-size:16px;font-weight:700}
                .rentals{margin-top:24px}.rentals h2{font-size:19px}.rental{padding:13px 0;border-top:1px solid #e7ece8;font-size:14px;display:flex;justify-content:space-between;gap:12px}
                .empty{color:#7a877f;font-size:14px}.refresh{background:transparent;color:#176b49;padding:8px}.refresh:hover{background:#e8f2eb}
                @media(max-width:760px){.layout{grid-template-columns:1fr}.intro{align-items:start;flex-direction:column}main{margin-top:24px}}
              </style>
            </head>
            <body>
            <header><h1>Driveway</h1><p>Simple, reliable vehicle rentals</p></header>
            <main>
              <div class="intro"><div><h2>Find your ride</h2><div class="muted">Choose a vehicle and book in a few steps.</div></div>
                <button class="refresh" id="refresh">Refresh vehicles</button></div>
              <div class="layout">
                <section><div class="vehicles" id="vehicles"></div>
                  <div class="rentals"><h2>Recent bookings</h2><div class="panel" id="rentals"></div></div>
                </section>
                <aside class="panel">
                  <h2>Book a vehicle</h2>
                  <form id="booking">
                    <label for="vehicleId">Vehicle</label><select id="vehicleId" name="vehicleId" required style="width:100%;padding:10px;border:1px solid #d5dfd8;border-radius:8px;background:white;font:inherit"></select>
                    <label for="name">Your name</label><input id="name" name="name" required maxlength="100">
                    <label for="phone">Phone number</label><input id="phone" name="phone" required maxlength="30">
                    <label for="days">Rental days</label><input id="days" name="days" type="number" min="1" max="365" value="1" required>
                    <button type="submit">Confirm booking</button>
                    <div class="message" id="message" role="status" aria-live="polite"></div>
                  </form>
                  <section id="receipt" class="receipt" aria-live="polite" hidden></section>
                </aside>
              </div>
            </main>
            <script>
            const vehiclesNode=document.getElementById('vehicles');
            const selectNode=document.getElementById('vehicleId');
            const messageNode=document.getElementById('message');
            const receiptNode=document.getElementById('receipt');
            const money=value=>'Rs. '+Number(value).toLocaleString('en-IN');
            async function api(path,options){const response=await fetch(path,options);const data=await response.json();if(!response.ok)throw new Error(data.error||'Request failed');return data}
            function showReceipt(booking){
              receiptNode.replaceChildren();
              const heading=document.createElement('h3');heading.textContent='Booking confirmed';
              receiptNode.append(heading);
              const details=[
                ['Customer',booking.customer],
                ['Phone',booking.phone],
                ['Vehicle',`${booking.vehicleType} - ${booking.vehicle}`],
                ['Vehicle ID',booking.vehicleId],
                ...(booking.featureLabel?[[booking.featureLabel,booking.featureValue]]:[]),
                ['Rental period',`${booking.days} day${booking.days===1?'':'s'}`],
                ['Rate per day',money(booking.dailyRate)]
              ];
              details.forEach(([label,value])=>{
                const row=document.createElement('div');row.className='receipt-line';
                const name=document.createElement('span');name.textContent=label;
                const detail=document.createElement('strong');detail.textContent=value;
                row.append(name,detail);receiptNode.append(row)
              });
              const total=document.createElement('div');total.className='receipt-line receipt-total';
              const totalLabel=document.createElement('span');totalLabel.textContent='Total amount due';
              const totalAmount=document.createElement('strong');totalAmount.textContent=money(booking.totalAmount);
              total.append(totalLabel,totalAmount);receiptNode.append(total);
              receiptNode.hidden=false
            }
            async function load(){
              try{
                const [vehicles,rentals]=await Promise.all([api('/api/vehicles'),api('/api/rentals')]);
                vehiclesNode.replaceChildren();
                selectNode.replaceChildren();
                const available=vehicles.filter(v=>v.available);
                if(!available.length){selectNode.add(new Option('No vehicles available',''));selectNode.disabled=true}
                else{selectNode.disabled=false;selectNode.add(new Option('Select a vehicle',''));available.forEach(v=>selectNode.add(new Option(`${v.brand} ${v.model} - ${money(v.dailyRate)}/day (ID ${v.id})`,v.id)))}
                vehicles.forEach(v=>{
                  const card=document.createElement('article');card.className='card';
                  const top=document.createElement('div');top.className='card-top';
                  const type=document.createElement('span');type.className='type';type.textContent=v.type;
                  const badge=document.createElement('span');badge.className='badge'+(v.available?'':' busy');badge.textContent=v.available?'Available':'Rented';
                  top.append(type,badge);
                  const title=document.createElement('h3');title.textContent=`${v.brand} ${v.model}`;
                  const id=document.createElement('div');id.className='id';id.textContent=`Vehicle #${v.id}`;
                  const feature=document.createElement('div');feature.className='feature';feature.textContent=v.featureLabel?`${v.featureLabel}: ${v.featureValue}`:'';
                  const price=document.createElement('div');price.className='price';price.textContent=money(v.dailyRate);const small=document.createElement('small');small.textContent=' / day';price.append(small);
                  const button=document.createElement('button');button.textContent=v.available?'Book this vehicle':'Currently rented';button.disabled=!v.available;button.addEventListener('click',()=>{selectNode.value=String(v.id);document.getElementById('name').focus()});
                  card.append(top,title,id,feature,price,button);vehiclesNode.append(card)
                });
                const rentalsNode=document.getElementById('rentals');rentalsNode.replaceChildren();
                if(!rentals.length){const empty=document.createElement('div');empty.className='empty';empty.textContent='No bookings yet.';rentalsNode.append(empty)}
                rentals.forEach(r=>{
                  const row=document.createElement('div');row.className='rental';
                  const detail=document.createElement('span');detail.textContent=`${r.customer} - ${r.vehicle} (${r.days} day${r.days===1?'':'s'})`;
                  const status=document.createElement('span');status.textContent=r.active?'Active':'Returned';status.className=r.active?'success':'muted';
                  row.append(detail,status);
                  if(r.active){const back=document.createElement('button');back.textContent='Return';back.style.padding='6px 10px';back.addEventListener('click',()=>returnVehicle(r.vehicleId));row.append(back)}
                  rentalsNode.append(row)
                })
              }catch(error){messageNode.textContent=error.message;messageNode.className='message error'}
            }
            document.getElementById('booking').addEventListener('submit',async event=>{
              event.preventDefault();messageNode.textContent='';messageNode.className='message';receiptNode.hidden=true;
              const bookingForm=event.currentTarget;
              const form=new URLSearchParams(new FormData(bookingForm));
              try{const result=await api('/api/bookings',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:form});
                messageNode.textContent='Your booking details and total are shown below.';messageNode.className='message success';showReceipt(result);bookingForm.reset();document.getElementById('days').value='1';await load()
              }catch(error){messageNode.textContent=error.message;messageNode.className='message error'}
            });
            async function returnVehicle(vehicleId){messageNode.textContent='';
              try{await api('/api/returns',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded'},body:new URLSearchParams({vehicleId})});messageNode.textContent='Vehicle returned successfully.';messageNode.className='message success';await load()}
              catch(error){messageNode.textContent=error.message;messageNode.className='message error'}
            }
            document.getElementById('refresh').addEventListener('click',load);load();
            </script>
            </body>
            </html>
            """;

    private VehicleRentalWeb() {
    }

    public static void start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
            server.createContext("/", VehicleRentalWeb::handle);
            server.start();
            System.out.println("Vehicle Rental System is running at http://localhost:8080");
            System.out.println("Press Ctrl+C to stop the server.");
        } catch (IOException e) {
            throw new IllegalStateException("Could not start the web server on port 8080.", e);
        }
    }

    private static void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        if ("/".equals(path) && "GET".equals(method)) {
            send(exchange, 200, "text/html; charset=utf-8", PAGE);
            return;
        }
        if ("/api/vehicles".equals(path) && "GET".equals(method)) {
            synchronized (VehicleRentalSystem.class) {
                send(exchange, 200, "application/json; charset=utf-8", vehiclesJson());
            }
            return;
        }
        if ("/api/rentals".equals(path) && "GET".equals(method)) {
            synchronized (VehicleRentalSystem.class) {
                send(exchange, 200, "application/json; charset=utf-8", rentalsJson());
            }
            return;
        }
        if ("/api/bookings".equals(path) && "POST".equals(method)) {
            try {
                Map<String, String> form = readForm(exchange);
                Rental rental = VehicleRentalSystem.createRental(
                        parseInt(form, "vehicleId"), form.get("name"),
                        form.get("phone"), parseInt(form, "days"));
                Vehicle vehicle = rental.getVehicle();
                send(exchange, 201, "application/json; charset=utf-8",
                        "{\"totalAmount\":" + rental.getTotalAmount()
                                + ",\"vehicleId\":" + vehicle.getVehicleId()
                                + ",\"vehicle\":" + jsonString(vehicle.getBrand() + " " + vehicle.getModel())
                                + ",\"vehicleType\":" + jsonString(vehicle.getType())
                                + ",\"featureLabel\":" + jsonString(vehicle.getFeatureLabel())
                                + ",\"featureValue\":" + vehicle.getFeatureValue()
                                + ",\"dailyRate\":" + vehicle.getRentPerDay()
                                + ",\"days\":" + rental.getDays()
                                + ",\"customer\":" + jsonString(rental.getCustomer().getName())
                                + ",\"phone\":" + jsonString(rental.getCustomer().getPhone()) + "}");
            } catch (IllegalArgumentException e) {
                send(exchange, 400, "application/json; charset=utf-8", errorJson(e.getMessage()));
            }
            return;
        }
        if ("/api/returns".equals(path) && "POST".equals(method)) {
            try {
                int vehicleId = parseInt(readForm(exchange), "vehicleId");
                if (!VehicleRentalSystem.returnVehicleById(vehicleId)) {
                    send(exchange, 404, "application/json; charset=utf-8",
                            errorJson("No active booking found for that vehicle."));
                } else {
                    send(exchange, 200, "application/json; charset=utf-8", "{\"returned\":true}");
                }
            } catch (IllegalArgumentException e) {
                send(exchange, 400, "application/json; charset=utf-8", errorJson(e.getMessage()));
            }
            return;
        }
        send(exchange, 404, "application/json; charset=utf-8", errorJson("Page not found."));
    }

    private static String vehiclesJson() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < VehicleRentalSystem.vehicles.length; i++) {
            Vehicle vehicle = VehicleRentalSystem.vehicles[i];
            if (i > 0) json.append(',');
            json.append("{\"id\":").append(vehicle.getVehicleId())
                    .append(",\"brand\":").append(jsonString(vehicle.getBrand()))
                    .append(",\"model\":").append(jsonString(vehicle.getModel()))
                    .append(",\"dailyRate\":").append(vehicle.getRentPerDay())
                    .append(",\"available\":").append(vehicle.isAvailable())
                    .append(",\"type\":").append(jsonString(vehicle.getType()))
                    .append(",\"featureLabel\":").append(jsonString(vehicle.getFeatureLabel()))
                    .append(",\"featureValue\":").append(vehicle.getFeatureValue()).append('}');
        }
        return json.append(']').toString();
    }

    private static String rentalsJson() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < VehicleRentalSystem.rentals.size(); i++) {
            Rental rental = VehicleRentalSystem.rentals.get(i);
            if (i > 0) json.append(',');
            Vehicle vehicle = rental.getVehicle();
            json.append("{\"vehicleId\":").append(vehicle.getVehicleId())
                    .append(",\"vehicle\":").append(jsonString(vehicle.getBrand() + " " + vehicle.getModel()))
                    .append(",\"customer\":").append(jsonString(rental.getCustomer().getName()))
                    .append(",\"days\":").append(rental.getDays())
                    .append(",\"totalAmount\":").append(rental.getTotalAmount())
                    .append(",\"active\":").append(rental.isActive()).append('}');
        }
        return json.append(']').toString();
    }

    private static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> values = new HashMap<>();
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) continue;
            int separator = pair.indexOf('=');
            String key = separator < 0 ? pair : pair.substring(0, separator);
            String value = separator < 0 ? "" : pair.substring(separator + 1);
            values.put(URLDecoder.decode(key, StandardCharsets.UTF_8),
                    URLDecoder.decode(value, StandardCharsets.UTF_8));
        }
        return values;
    }

    private static int parseInt(Map<String, String> form, String field) {
        try {
            return Integer.parseInt(form.getOrDefault(field, "").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Enter a valid " + field + ".");
        }
    }

    private static String jsonString(String value) {
        StringBuilder escaped = new StringBuilder("\"");
        for (char character : value.toCharArray()) {
            switch (character) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
                }
            }
        }
        return escaped.append('"').toString();
    }

    private static String errorJson(String message) {
        return "{\"error\":" + jsonString(message) + "}";
    }

    private static void send(HttpExchange exchange, int status, String contentType, String body)
            throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, response.length);
        try (var output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
