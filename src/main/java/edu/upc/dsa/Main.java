package edu.upc.dsa;

import edu.upc.dsa.util.Conexion;
import io.swagger.jaxrs.config.BeanConfig;
import org.apache.log4j.Logger;
import io.swagger.jersey.listing.ApiListingResourceJSON;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.grizzly.http.server.StaticHttpHandler;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;

/**
 * Main class.
 *
 */
public class Main {
    // Puerto: variable de entorno SERVER_PORT (por defecto 8080)
    public static final String PUERTO = System.getenv("SERVER_PORT") != null ? System.getenv("SERVER_PORT") : "8080";

    // Nombre con el que se ve el servidor desde fuera (para Swagger): SERVER_PUBLIC_HOST, p. ej. dsa3.upc.edu:8080
    public static final String HOST_PUBLICO = System.getenv("SERVER_PUBLIC_HOST") != null ? System.getenv("SERVER_PUBLIC_HOST") : "localhost:" + PUERTO;

    // 0.0.0.0 = acepta conexiones de cualquier ordenador (con localhost solo aceptaria las del propio ordenador)
    public static final String BASE_URI = "http://0.0.0.0:" + PUERTO + "/dsaApp/";

    /**
     * Starts Grizzly HTTP server exposing JAX-RS resources defined in this application.
     * @return Grizzly HTTP server.
     */
    public static HttpServer startServer() {
        // create a resource config that scans for JAX-RS resources and providers
        // in edu.upc.dsa package
        final ResourceConfig rc = new ResourceConfig().packages("edu.upc.dsa.services");

        rc.register(io.swagger.jaxrs.listing.ApiListingResource.class);
        rc.register(io.swagger.jaxrs.listing.SwaggerSerializers.class);

        BeanConfig beanConfig = new BeanConfig();

        beanConfig.setHost(HOST_PUBLICO);
        beanConfig.setBasePath("/dsaApp");
        beanConfig.setContact("support@example.com");
        beanConfig.setDescription("REST API del joc El Golpe");
        beanConfig.setLicenseUrl("http://www.apache.org/licenses/LICENSE-2.0.html");
        beanConfig.setResourcePackage("edu.upc.dsa.services");
        beanConfig.setTermsOfServiceUrl("http://www.example.com/resources/eula");
        beanConfig.setTitle("El Golpe API");
        beanConfig.setVersion("1.0.0");
        beanConfig.setScan(true);

        // create and start a new instance of grizzly http server
        // exposing the Jersey application at BASE_URI
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }


    /**
     * Main method.
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException {
        if (!Conexion.comprobar()) {
            Logger.getLogger(Main.class).error("El servidor no arranca sin base de datos");
            return;
        }
        final HttpServer server = startServer();

        StaticHttpHandler staticHttpHandler = new StaticHttpHandler("./public/");
        server.getServerConfiguration().addHttpHandler(staticHttpHandler, "/");


        System.out.println(String.format("Jersey app started with WADL available at "
                + "%sapplication.wadl\nHit enter to stop it...", BASE_URI));

        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));

        // Con teclado: Enter para parar. Sin teclado (nohup, screen...) read() devuelve -1 de golpe:
        // en ese caso nos quedamos esperando para que el servidor no se apague solo.
        if (System.in.read() == -1) {
            try {
                Thread.currentThread().join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        server.stop();
    }
}

