package sd2526.trab.clients;

import sd2526.trab.api.Message;
import sd2526.trab.api.User;
import sd2526.trab.api.java.Result;

import java.net.URI;

public class RestGatewayClient {
    private final RestUsersClient usersClient;
    private final RestMessagesClient messagesClient;
    public RestGatewayClient(URI serverURI){
        this.usersClient = new RestUsersClient(serverURI);
        this.messagesClient = new RestMessagesClient(serverURI);
    }
    public Result<User> getUser(String userName, String password){
      return usersClient.getUser(userName,password);
    }
    public Result<String> sendMessage(String password, Message msg){
        return messagesClient.postMessage(password,msg);
    }
}
