package sd2526.trab.clients.UserClients;

import java.io.IOException;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestUsers;

public class UpdateUserClient {

    public static void main(String[] args) throws IOException {

        if( args.length != 6) {
            System.err.println( "Use: java " + UpdateUserClient.class.getCanonicalName() + " url name pwd newPwd newDisplayName newDomain");
            return;
        }

        String serverUrl = args[0];
        String name = args[1];
        String pwd = args[2];
        String newPwd = args[3];
        String newDisplayName = args[4];
        String newDomain = args[5];

        User usr = new User( name, newPwd, newDisplayName, newDomain);

        System.out.println("Sending request to server.");

        ClientConfig config = new ClientConfig();
        Client client = ClientBuilder.newClient(config);

        WebTarget target = client.target(serverUrl).path(RestUsers.PATH);
        Response r = target.path(name).queryParam(RestUsers.PWD,pwd).request().
                accept(MediaType.APPLICATION_JSON).
                put(Entity.entity(usr,MediaType.APPLICATION_JSON));

        if (r.getStatus() == Response.Status.OK.getStatusCode() && r.hasEntity()){
            System.out.println("Success:");
            User user = r.readEntity(User.class);
            System.out.println("User: "+ user);
        } else {
            System.out.println("Error: HTTP error status: " + r.getStatus());
        }



    }

}
