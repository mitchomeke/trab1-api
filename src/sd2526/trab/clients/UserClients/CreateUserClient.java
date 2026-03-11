package sd2526.trab.clients.UserClients;



import java.io.IOException;

import org.glassfish.jersey.client.ClientConfig;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestUsers;


public class CreateUserClient {

    public static void main(String[] args) throws IOException {

        if( args.length != 5) {
            System.err.println( "Use: java " + CreateUserClient.class.getCanonicalName() + " url name pwd displayName domain");
            return;
        }

        String serverUrl = args[0];
        String name = args[1];
        String pwd = args[2];
        String displayName = args[3];
        String domain = args[4];

        User usr = new User(name, pwd, displayName, domain);

        System.out.println("Sending request to server.");

        ClientConfig config = new ClientConfig();
        Client client = ClientBuilder.newClient(config);

        WebTarget target = client.target( serverUrl ).path( RestUsers.PATH );

        Response r = target.request()
                .accept(MediaType.APPLICATION_JSON)
                .post(Entity.entity(usr, MediaType.APPLICATION_JSON));

        if( r.getStatus() == Status.OK.getStatusCode() && r.hasEntity() )
            System.out.println("Success, created user with id: " + r.readEntity(String.class) );
        else
            System.out.println("Error, HTTP error status: " + r.getStatus() );

    }

}
