package sd2526.trab.server.resources;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import sd2526.trab.api.Message;
import sd2526.trab.api.User;
import sd2526.trab.api.java.Messages;
import sd2526.trab.api.java.Result;
import sd2526.trab.api.rest.RestMessages;
import sd2526.trab.clients.RestMessagesClient;
import sd2526.trab.clients.RestUsersClient;
import sd2526.trab.server.persistence.Hibernate;
import sd2526.trab.*;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import sd2526.trab.api.*;

@Singleton
public class MessagesResource implements RestMessages {
    private final RestUsersClient users;
    private final Hibernate hibernate;
    private final String myDomain;
    private final Discovery discovery;
    private static final String SECRT = "SECRET";

    private static Logger log = Logger.getLogger(MessagesResource.class.getName());

    public MessagesResource(){
        myDomain = System.getProperty("mydomain","defaultDomain");
        discovery = Discovery.getInstance();
        URI userServerUri = discovery.lookup(myDomain,"users");
        users = new RestUsersClient(userServerUri);
        hibernate = Hibernate.getInstance();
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
        Result<User> result = users.getUser(msg.getSender(),pwd);
        User sender = result.value();
        if (result.isOK()){
            String generatedId = UUID.randomUUID().toString();
            msg.setId(generatedId);
            msg.setCreationTime(System.currentTimeMillis());
            Set<String> recipients = msg.getDestination();
            Set<String> localNames = new HashSet<>();
            Set<String> remoteDomain = new HashSet<>();
            String formatSender = String.format("%s <%s@%s>",sender.getDisplayName(),sender.getName(),sender.getDomain());
            msg.setSender(formatSender);
            for (String name : recipients){
                if (name.contains("@")){
                    String[] splitName = name.split("@");
                    String userPart = splitName[0];
                    String domainPart = splitName[1];

                    if (domainPart.equals(myDomain)){
                        localNames.add(userPart);
                    } else {
                        remoteDomain.add(domainPart);
                    }
                } else {
                    localNames.add(name);
                }
            }
            for(String name : localNames){
                if (!users.getUser(name,null).isOK()){
                    throw new WebApplicationException("Recipient" + name + "does not exist" + Result.ErrorCode.NOT_FOUND);
                }
            }
            hibernate.persist(msg);
            if (!remoteDomain.isEmpty()){
                propagateToRemote(msg,remoteDomain);
            }
        } else {
            throw new WebApplicationException("Sender" + msg.getSender() + "does not exist"+ Result.ErrorCode.NOT_FOUND);
        }
        return msg.getId();
    }

    private void propagateToRemote(Message msg, Set<String> remoteDomain) {
        new Thread(() -> {
            try {
                for (String domain : remoteDomain){
                    URI serviceURI = discovery.lookup(domain, Messages.SERVICE_NAME);
                    var messagesClient = new RestMessagesClient(serviceURI);
                    messagesClient.postMessage(SECRT,msg);
                }
            }catch (Exception x){
                x.printStackTrace();
            }
        }).start();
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
