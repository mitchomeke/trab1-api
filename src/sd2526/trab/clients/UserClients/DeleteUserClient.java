package sd2526.trab.clients.UserClients;

import java.io.IOException;

import org.glassfish.jersey.client.ClientConfig;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestUsers;

public class DeleteUserClient {

    public static void main(String[] args) throws IOException {

        if( args.length != 3) {
            System.err.println( "Use: java " + DeleteUserClient.class.getCanonicalName() + " url name pwd");
            return;
        }

        String serverUrl = args[0];
        String name = args[1];
        String pwd = args[2];

        System.out.println("Sending request to server.");

        ClientConfig config = new ClientConfig();
        Client client = ClientBuilder.newClient(config);

        WebTarget target = client.target( serverUrl ).path( RestUsers.PATH );

        Response r = target.path( name )
                .queryParam(RestUsers.PWD, pwd).request()
                .accept(MediaType.APPLICATION_JSON)
                .delete();

        if( r.getStatus() == Status.OK.getStatusCode() && r.hasEntity() ) {
            System.out.println("Success:");
            User usr = r.readEntity(User.class);
            System.out.println( "User : " + usr);
        } else
            System.out.println("Error, HTTP error status: " + r.getStatus() );

    }

}
