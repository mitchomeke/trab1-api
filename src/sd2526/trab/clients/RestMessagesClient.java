package sd2526.trab.clients;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.client.ClientProperties;
import sd2526.trab.api.Message;
import sd2526.trab.api.java.Messages;
import sd2526.trab.api.java.Result;
import sd2526.trab.api.rest.RestMessages;
import sd2526.trab.api.rest.RestUsers;

import java.net.URI;
import java.util.List;
import java.util.logging.Logger;

import static sd2526.trab.clients.RestUsersClient.getErrorCodeFrom;

public class RestMessagesClient implements Messages{
    final URI serverURI;
    final Client client;
    final ClientConfig config;

    final WebTarget target;

    private static Logger Log = Logger.getLogger(RestMessagesClient.class.getName());

    protected static final int READ_TIMEOUT = 5000;
    protected static final int CONNECT_TIMEOUT = 5000;

    protected static final int MAX_RETRIES = 3;
    protected static final int RETRY_SLEEP = 5000;


    public RestMessagesClient(URI serverURI) {
        this.config = new ClientConfig();
        this.serverURI = serverURI;
        config.property(ClientProperties.READ_TIMEOUT,READ_TIMEOUT);
        config.property(ClientProperties.CONNECT_TIMEOUT,CONNECT_TIMEOUT);
        this.client = ClientBuilder.newClient(config);
        target = client.target(serverURI).path(RestMessages.PATH);
    }

    @Override
    public Result<String> postMessage(String pwd, Message msg) {
        for (int i = 0; i < MAX_RETRIES;i++){
            try {
                Response r = target.path(msg.getSender())
                        .queryParam(RestMessages.PWD,pwd)
                        .request().accept(MediaType.APPLICATION_JSON)
                        .post(Entity.entity(msg,MediaType.APPLICATION_JSON));

                int statusCode = r.getStatus();
                if (statusCode != Response.Status.OK.getStatusCode()){
                    return Result.error(getErrorCodeFrom(statusCode));
                }
                return Result.ok(r.readEntity(String.class));
            } catch (ProcessingException e){
                Log.info(e.getMessage());;
                try {
                    Thread.sleep(RETRY_SLEEP);
                } catch (InterruptedException d){

                }
            } catch (Exception x){
                x.printStackTrace();
            }
        }
        return Result.error(Result.ErrorCode.TIMEOUT);
    }

    @Override
    public Result<Message> getInboxMessage(String name, String mid, String pwd) {
        try {
            Response r = target.path(RestMessages.MBOX).path(name).path(mid)
                    .queryParam(RestMessages.PWD,pwd).request().
                    accept(MediaType.APPLICATION_JSON).get();
            int statusCode = r.getStatus();
            if (statusCode != Response.Status.OK.getStatusCode()){
                return Result.error(getErrorCodeFrom(statusCode));
            }
            return Result.ok(r.readEntity(Message.class));
        } catch (ProcessingException e ){
            Result.error(Result.ErrorCode.TIMEOUT);
        } catch (Exception x){
            x.printStackTrace();
        }
        return Result.error(Result.ErrorCode.TIMEOUT);
    }

    @Override
    public Result<List<String>> getAllInboxMessages(String name, String pwd) {
        Response r = target.path(RestMessages.MBOX).path(name)
                .queryParam(RestMessages.PWD,pwd).request().
                accept(MediaType.APPLICATION_JSON).get();
        int statusCode = r.getStatus();
        if (statusCode != Response.Status.OK.getStatusCode()){
            return Result.error(getErrorCodeFrom(statusCode));
        }
        return Result.ok(r.readEntity(new GenericType<List<String>>(){}));
    }

    @Override
    public Result<Void> removeInboxMessage(String name, String mid, String pwd) {
        Response r = target.path(RestMessages.MBOX).
                path(name).path(mid).queryParam(RestMessages.PWD,pwd).
                request().accept(MediaType.APPLICATION_JSON).delete();
        return voidResult(r);
    }

    @Override
    public Result<Void> deleteMessage(String name, String mid, String pwd) {
        Response r = target.path(name).
                path(mid).queryParam(RestMessages.PWD,pwd).
                request().accept(MediaType.APPLICATION_JSON).delete();
              return voidResult(r);
    }

    @Override
    public Result<List<String>> searchInbox(String name, String pwd, String query) {
        Response r = target.path(RestMessages.MBOX).
                path(name).queryParam(RestMessages.PWD,pwd).
                queryParam(RestMessages.QUERY,query).request().
                accept(MediaType.APPLICATION_JSON).get();

        int statusCode = r.getStatus();
        if (statusCode != Response.Status.OK.getStatusCode()){
            return Result.error(getErrorCodeFrom(statusCode));
        }
        return Result.ok(r.readEntity(new GenericType<List<String>>(){}));
    }
    private Result<Void> voidResult(Response r){
        try {
            int statusCode = r.getStatus();
            if (statusCode == Response.Status.OK.getStatusCode()
                    || statusCode == Response.Status.NO_CONTENT.getStatusCode()) {
                return Result.ok(null);
            }
            return Result.error(getErrorCodeFrom(statusCode));
        } finally {
            r.close();
        }
        }
}
