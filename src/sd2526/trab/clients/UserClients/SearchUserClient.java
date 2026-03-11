package sd2526.trab.clients.UserClients;

import java.io.IOException;
import java.util.List;

import org.glassfish.jersey.client.ClientConfig;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestUsers;

public class SearchUserClient {

    public static void main(String[] args) throws IOException {

        if( args.length != 4) {
            System.err.println( "Use: java " + SearchUserClient.class.getCanonicalName() + " url name pwd query");
            return;
        }

        String serverUrl = args[0];
        String name = args[1];
        String pwd = args[2];
        String query = args[3];

        System.out.println("Sending request to server.");

        ClientConfig config = new ClientConfig();
        Client client = ClientBuilder.newClient(config);

        WebTarget target = client.target( serverUrl ).path( RestUsers.PATH );

        Response r = target.queryParam(RestUsers.NAME, name)
                .queryParam(RestUsers.PWD, pwd)
                .queryParam(RestUsers.QUERY, query).request()
                .accept(MediaType.APPLICATION_JSON)
                .get();

        if( r.getStatus() == Status.OK.getStatusCode() && r.hasEntity() ) {
            List<User> users = r.readEntity(new GenericType<List<User>>() {});
            System.out.println("Success: (" + users.size() + " users)");
            users.stream().forEach( u -> System.out.println( u));
        } else
            System.out.println("Error, HTTP error status: " + r.getStatus() );

    }

}

