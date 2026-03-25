package sd2526.trab.server.resources;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import sd2526.trab.api.Message;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestMessages;
import sd2526.trab.server.persistence.Hibernate;
import sd2526.trab.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import sd2526.trab.api.*;

@Singleton
public class MessagesResource implements RestMessages {
    private final UsersResource users;
    private final Hibernate hibernate;
    private final String domain;
    private final Discovery discovery;

    private static Logger log = Logger.getLogger(MessagesResource.class.getName());

    public MessagesResource(UsersResource users){
        this.users = users;
        hibernate = Hibernate.getInstance();
        domain = System.getProperty("mydomain","defaultDomain");
        discovery = Discovery.DISCOVERY_ADDR;
    }

    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public String postMessage(@QueryParam(PWD) String pwd, Message msg) {
        log.info("postMessage: " + msg);

        if (msg.getSubject() == null || msg.getContents() == null || msg.getId() == null
                || msg.getSender() == null || msg.getDestination() == null || pwd == null) {
            log.info("Message object invalid or Password is Null");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User user = users.getUser(msg.getSender(),pwd);

    }

    @GET
    @Path("/{"+NAME+"}")
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public Message getMessage(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {
        log.info("getSender : name = " + name + "; pwd = " + pwd + "message id : mid = " + mid);
        if (name == null || pwd == null || mid == null){
            log.info("Name or Password or Message Id null.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User user = users.getUser(name,pwd);

    }

    @GET
    @Path("/{"+NAME+"}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public List<String> getMessages(@PathParam(NAME) String name, @QueryParam(PWD) String pwd, @QueryParam(QUERY) String query) {
        log.info("getUserName : name = " + name + "; pwd = " + pwd + "message query : query = " + query);
        if (name == null || pwd == null || query == null){
            log.info("Name or Password or Query null.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

    }


    @DELETE
    @Path("/{"+NAME+"}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Override
    public void removeFromUserInbox(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {
        Message message = getMessage(name,mid,pwd);

    }

    @DELETE
    @Path("/{"+NAME+"}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Override
    public void deleteMessage(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {
        log.info("getSenderName : name = " + name + "; pwd = " + pwd + "message id : id = " + mid);
        if (name == null || pwd == null || mid == null){
            log.info("Name or Password or Message id null.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User user;
    }
}
