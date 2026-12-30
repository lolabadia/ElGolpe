package edu.upc.dsa.services;

import edu.upc.dsa.domain.models.Museo;
import edu.upc.dsa.domain.models.Vigilante;
import edu.upc.dsa.domain.repository.MuseoManager;
import edu.upc.dsa.domain.repository.MuseoManagerImpl;
import edu.upc.dsa.dto.MapaTO;
import edu.upc.dsa.dto.MuseoDetalleTO;
import edu.upc.dsa.dto.MuseoResumenTO;
import edu.upc.dsa.exceptions.MapaNoValido;
import edu.upc.dsa.exceptions.MuseoNoEncontrado;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Api(value = "/elgolpe/museos", description = "Museos que se pueden robar")
@Path("/elgolpe/museos")
public class MuseosService {

    private MuseoManager mm;

    public MuseosService() {
        this.mm = MuseoManagerImpl.getInstance();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Listar los museos (sin mapa)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Lista de museos", response = MuseoResumenTO.class, responseContainer = "List")
    })
    public Response getMuseos() {
        List<MuseoResumenTO> lista = new ArrayList<>();
        for (Museo m : mm.getMuseos()) lista.add(new MuseoResumenTO(m));
        GenericEntity<List<MuseoResumenTO>> entity = new GenericEntity<List<MuseoResumenTO>>(lista) {};
        return Response.status(200).entity(entity).build();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Detalle de un museo: mapa y vigilantes")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Museo con su mapa y sus vigilantes", response = MuseoDetalleTO.class),
            @ApiResponse(code = 404, message = "No existe el museo")
    })
    public Response getMuseo(@PathParam("id") int id) {
        try {
            Museo m = mm.getMuseo(id);
            if (m == null) throw new MuseoNoEncontrado();
            List<Vigilante> vigilantes = mm.getVigilantes(id);
            return Response.status(200).entity(new MuseoDetalleTO(m, vigilantes)).build();
        } catch (MuseoNoEncontrado e) {
            return Response.status(404).build();
        }
    }

    @PUT
    @Path("/{id}/mapa")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.TEXT_PLAIN)
    @ApiOperation(value = "Cambiar el mapa de un museo (editor de mapas)")
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "Mapa guardado"),
            @ApiResponse(code = 400, message = "El mapa no tiene el tamano del museo o tiene algun error"),
            @ApiResponse(code = 404, message = "No existe el museo")
    })
    public Response guardarMapa(@PathParam("id") int id, MapaTO m) {
        if (m == null || m.getFilas() == null) return error400("Falta el mapa");
        try {
            mm.guardarMapa(id, m.getFilas());
            return Response.status(200).build();
        } catch (MuseoNoEncontrado e) {
            return Response.status(404).build();
        } catch (MapaNoValido e) {
            return error400(e.getMessage());
        }
    }

    private Response error400(String motivo) {
        return Response.status(400).entity(motivo).type(MediaType.TEXT_PLAIN + ";charset=UTF-8").build();
    }
}
