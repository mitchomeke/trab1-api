package sd2526.trab.server.resources;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import sd2526.trab.api.Message;
import sd2526.trab.api.rest.RestMessages;

import java.util.List;

public class MessagesResource implements RestMessages {
    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public String postMessage(@QueryParam(PWD) String pwd, Message msg) {
        return "";
    }

    @GET
    @Path("/{"+NAME+"}")
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public Message getMessage(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {
        return null;
    }

    @GET
    @Path("/{"+NAME+"}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public List<String> getMessages(@PathParam(NAME) String name, @QueryParam(PWD) String pwd, String query) {
        return List.of();
    }


    @DELETE
    @Path("/{"+NAME+"}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public void removeFromUserInbox(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {

    }

    @DELETE
    @Path("/{"+NAME+"}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public void deleteMessage(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {

    }
}
