package sd2526.trab.server.resources;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import sd2526.trab.api.Message;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestMessages;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Singleton
public class MessagesResource implements RestMessages {
    private final UsersResource users;
    //Map of User to his messages sent (Sender, <Message, Recipients>)
    private final Map<User, Map<Message, Set<String>>> messagesSent;
    //Map of UserName to his inboxes (Reciever, <Sender, Messages>)
    private final Map<String, Map<String,ArrayList<Message>>> messagesInbox;
    private static Logger log = Logger.getLogger(MessagesResource.class.getName());

    public MessagesResource(UsersResource users){
        this.users = users;
        messagesSent = new ConcurrentHashMap<>();
        messagesInbox = new ConcurrentHashMap<>();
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

        Map<Message,Set<String>> recipients = new ConcurrentHashMap<>();
        recipients.put(msg,msg.getDestination());

        Map<Message, Set<String>> existing;

        if ((existing = messagesSent.putIfAbsent(user,recipients)) != null){
            for (User sender: messagesSent.keySet()){
                if (sender.getPwd().equals(pwd) && sender.getName().equals(msg.getSender())){
                    if (messagesSent.get(sender) == existing){
                        continue;
                    }
                }
            }
            log.info("Sender already exists with different details");
            throw new WebApplicationException(Response.Status.CONFLICT);
        }

        Set<String> recipientsOfMessage = msg.getDestination();
        Map<String,ArrayList<Message>> recieverInbox = new ConcurrentHashMap<>();


        msg.setCreationTime(System.currentTimeMillis());
        ArrayList<Message> listOfMessages = new ArrayList<Message>();
        listOfMessages.add(msg);
        recieverInbox.put(msg.getSender(),listOfMessages);

        for (String reciever : recipientsOfMessage){
            if (messagesInbox.putIfAbsent(reciever, recieverInbox) != null){
                messagesInbox.get(reciever).get(msg.getSender()).add(msg);
            }
        }

        return msg.getId();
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
        for (ArrayList<Message> messages : messagesInbox.get(user.getName()).values()){
            for (Message message : messages){
                for (String recipient : message.getDestination()){
                    if (message.getId().equals(mid) && recipient.equals(name)){
                        return message;
                    }
                }
            }
        }
        log.info("Message does not exist");
        throw new WebApplicationException(Response.Status.FORBIDDEN);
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
        User user;
        if ((user = users.getUser(name,pwd)) == null || messagesInbox.get(name) == null){
            log.info("User does not exist or User has no Inbox");
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        } else {
            List<String> messages = new ArrayList<String>();
            for (ArrayList<Message> allMessages : messagesInbox.get(user.getName()).values()){
                for (Message message : allMessages){
                    if (message.getSubject().contains(query) || message.getContents().contains(query)){
                        messages.add(message.getId());
                        return messages;
                    }
                }
            }
        }
        log.info("No Message found with query");
        throw new WebApplicationException(Response.Status.CONFLICT);
    }


    @DELETE
    @Path("/{"+NAME+"}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Override
    public void removeFromUserInbox(@PathParam(NAME) String name, String mid, @QueryParam(PWD) String pwd) {
        Message message = getMessage(name,mid,pwd);
        messagesInbox.get(name).values().remove(message);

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
        if ((user = users.getUser(name,pwd)) != null){
            for(Message message : messagesSent.get(user).keySet()){
                if (message.getId().equals(mid) && (System.currentTimeMillis() - message.getCreationTime()) < 30 * 1000){
                    messagesSent.get(user).remove(message,messagesSent.get(user).get(message));
                    for (String reciever  : messagesInbox.keySet()){
                        Map<String, ArrayList<Message>> inbox = messagesInbox.get(reciever);
                        Collection<ArrayList<Message>> messages = inbox.values();
                        for (ArrayList<Message> message1 : messages){
                            for (Message message2 : message1){
                                if (message2.getId().equals(mid)){
                                    message1.remove(message);
                                    inbox.putIfAbsent(reciever,message1);
                                }
                            }
                        }
                    }
                }
            }
        }

    }
}
