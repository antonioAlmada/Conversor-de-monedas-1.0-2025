//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
pimport java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import org.json.JSONObject;

public class ConversorMonedas {

    public static void main(String[] args) {
        // La URL de la API de tasas de cambio.
        // Se usa una API pública y gratuita (https://www.frankfurter.app) para este ejemplo.
        String apiUrl = "https://api.frankfurter.app/latest";

        // Un conjunto de monedas de interés para un acceso rápido.
        // Puedes modificar esta lista según tus necesidades.
        Set<String> monedasInteres = new HashSet<>();
        monedasInteres.add("USD");
        monedasInteres.add("JPY");
        monedasInteres.add("GBP");
        monedasInteres.add("MXN");
        monedasInteres.add("CLP");
        monedasInteres.add("ARS");

        try {
            // 1. Conexión a la API
            URL url = new URL(apiUrl);
            HttpURLConnection conexion = (HttpURLConnection) url.openConnection();
            conexion.setRequestMethod("GET");
            conexion.connect();

            int codigoRespuesta = conexion.getResponseCode();
            if (codigoRespuesta != 200) {
                throw new RuntimeException("Ocurrió un error en la conexión. Código de respuesta: " + codigoRespuesta);
            }

            // 2. Leer la respuesta JSON
            BufferedReader in = new BufferedReader(new InputStreamReader(conexion.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();
            conexion.disconnect();

            // 3. Parsear el JSON y manipular los datos
            JSONObject jsonObject = new JSONObject(content.toString());
            JSONObject rates = jsonObject.getJSONObject("rates");

            // Imprimir las tasas de cambio filtradas
            System.out.println("Tasa de cambio del día (" + jsonObject.getString("date") + ") basada en " + jsonObject.getString("base") + ":");
            System.out.println("--------------------------------------------------------------------------");

            for (String moneda : monedasInteres) {
                // Verificar si la moneda existe en la respuesta de la API antes de intentar acceder a ella
                if (rates.has(moneda)) {
                    double tasa = rates.getDouble(moneda);
                    System.out.println("1 " + jsonObject.getString("base") + " = " + tasa + " " + moneda);
                } else {
                    System.out.println("La moneda " + moneda + " no se encontró en la respuesta de la API.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}