import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

public class TestModels {
    public static void main(String[] args) throws Exception {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            Properties props = new Properties();
            props.load(Files.newInputStream(Paths.get("src/main/resources/application.properties")));
            apiKey = props.getProperty("gemini.api.key");
        }
        
        if (apiKey == null || apiKey.isEmpty()) {
            System.out.println("API key not found!");
            return;
        }
        
        // Remove ${} if present
        if (apiKey.startsWith("${")) {
            System.out.println("API key is an environment variable reference, please run with GEMINI_API_KEY set.");
            return;
        }

        URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models?key=" + apiKey);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        
        int status = con.getResponseCode();
        System.out.println("Status: " + status);
        
        BufferedReader in = new BufferedReader(new InputStreamReader(
            status > 299 ? con.getErrorStream() : con.getInputStream()));
        String inputLine;
        StringBuffer content = new StringBuffer();
        while ((inputLine = in.readLine()) != null) {
            content.append(inputLine).append("\n");
        }
        in.close();
        con.disconnect();
        System.out.println(content.toString());
    }
}
