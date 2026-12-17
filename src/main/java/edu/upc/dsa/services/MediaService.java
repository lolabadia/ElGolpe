package edu.upc.dsa.services;

import io.swagger.annotations.Api;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.GenericEntity;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@Api(value = "/elgolpe/media", description = "Videos de soporte")
@Path("/elgolpe/media")
public class MediaService {

    public static class Video {
        private String video;
        private String description;

        public Video() {
        }

        public Video(String video, String description) {
            this.video = video;
            this.description = description;
        }

        public String getVideo() { return video; }
        public void setVideo(String video) { this.video = video; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getVideos() {
        System.out.println("GET /media: lista de videos");
        List<Video> videos = new ArrayList<>();
        videos.add(new Video("https://www.youtube.com/watch?v=dQw4w9WgXcQ", "Este video es un rickroll"));
        videos.add(new Video("https://www.youtube.com/video1", "Este video es del proyecto"));
        GenericEntity<List<Video>> entity = new GenericEntity<List<Video>>(videos) {};
        return Response.status(200).entity(entity).build();
    }
}
