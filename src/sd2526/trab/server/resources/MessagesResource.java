package sd2526.trab.server.resources;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import sd2526.trab.api.Message;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestMessages;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Singleton
public class MessagesResource implements RestMessages {
    private final Map<Message, Map<User, Set<String>>> messages;
    private static Logger log = Logger.getLogger(MessagesResource.class.getName());

    public MessagesResource(){
        messages = new ConcurrentHashMap<>();

    }

    @POST
    @Path("/")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public String postMessage(@QueryParam(PWD) String pwd, Message msg) {
        log.info("postMessage: " + msg);

        if (msg.getSubject() == null || msg.getContents() == null || msg.getId() == null
                || msg.getSender() == null || msg.getDestination() == null) {
            log.info("Message object invalid.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

            User sender = new User();
            sender.setName(msg.getSender());
            sender.setPwd(pwd);

            Map<User,Set<String>> relation = new ConcurrentHashMap<>();
            relation.put(sender,msg.getDestination());
            Message existing = (Message) messages.putIfAbsent(msg,relation);

        if (existing != null) {
            // Same message (same subject, content) is considered a success
            if (existing.getSubject().equals(msg.getSubject()) && existing.getContents().equals(msg.getSubject())) {
                return existing.getSender() + "@" + sender.getDomain();
            }
            log.info("Message already exists with different data.");
            throw new WebApplicationException(Response.Status.CONFLICT);
        }

        return msg.getSender() + "@" + sender.getDomain();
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
            Message ConfirmedMessage = null;

            for (Message message : messages.keySet()){
                Map<User, Set<String>> usersMap = messages.get(message);
                Set<User> usersSet = usersMap.keySet();
                for (User user : usersSet){
                    if (user.getName().equals(name) && user.getPwd().equals(pwd) && message.getId().equals(mid)){
                        ConfirmedMessage = message;
                        return ConfirmedMessage;
                    }
                }
        }

        log.info("User does not exist or Password is incorrect or Message does not exist.");
        throw new WebApplicationException(Response.Status.FORBIDDEN);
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
    @Override
    public void removeFromUserInbox(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {

    }

    @DELETE
    @Path("/{"+NAME+"}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Override
    public void deleteMessage(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {

    }
}
