package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Insignia;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.log4j.Logger;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimo 2 (EJ1): insignias de un usuario.
 * Es una ruta DUMMY: no usa la base de datos. Devuelve una lista fija que depende del id del usuario
 * (cada usuario tiene insignias diferentes) y escribe por consola lo que devuelve.
 */
@Api(value = "/elgolpe/user", description = "Insignias de los usuarios (minimo 2)")
@Path("/elgolpe/user")
public class InsigniasService {

    final static Logger logger = Logger.getLogger(InsigniasService.class);

    private static final String KERMIT = "https://cdn.pixabay.com/photo/2017/07/11/15/51/kermit-2493979_1280.png";
    private static final String ICONO = "https://api.dicebear.com/9.x/icons/png?size=128&seed=";

    @GET
    @Path("/{id}/badges")
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Insignias de un usuario", notes = "Ruta dummy: cada usuario tiene unas insignias diferentes")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Lista de insignias", response = Insignia.class, responseContainer = "List")
    })
    public Response getInsignias(@PathParam("id") int id, @Context UriInfo uriInfo) {
        logger.info("GET /user/" + id + "/badges");

        // iconos de los objetos de la tienda (public/img/objetos/), servidos por este mismo servidor
        String ganzua = uriInfo.getBaseUri().resolve("/img/objetos/1.png").toString();
        String bombaHumo = uriInfo.getBaseUri().resolve("/img/objetos/2.png").toString();

        List<Insignia> insignias = new ArrayList<>();
        if (id % 2 == 1) {
            insignias.add(new Insignia("master del universo", KERMIT));
            insignias.add(new Insignia("ladron de guante blanco", ICONO + "Glove"));
            insignias.add(new Insignia("sombra silenciosa", ICONO + "Moon"));
        } else {
            insignias.add(new Insignia("aprendiz de la ganzua", ganzua));   // novato
            insignias.add(new Insignia("maestro de la fuga", bombaHumo));   // avanzada
        }

        logger.info("insignias del usuario " + id + ": " + insignias);
        GenericEntity<List<Insignia>> entity = new GenericEntity<List<Insignia>>(insignias) {};
        return Response.status(200).entity(entity).build();
    }
}
