package sd2526.trab.server.resources;

import jakarta.inject.Singleton;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestUsers;

import javax.swing.text.html.parser.Entity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Singleton
public class UsersResource implements RestUsers {
    private final Map<String,User> users;
    private static Logger Log = Logger.getLogger(UsersResource.class.getName());

    public UsersResource() {
        this.users = new ConcurrentHashMap<String, User>();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Override
    public String postUser(User user) {
        Log.info("postUser : " + user);

        // Check if user data is valid
        if (user.getName() == null || user.getPwd() == null || user.getDisplayName() == null
                || user.getDomain() == null) {
            Log.info("User object invalid.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        // Insert new user, checking if name already exists
        User existing = users.putIfAbsent(user.getName(), user);
        if (existing != null) {
            // Same user (same pwd and displayName) is considered a success
            if (existing.getPwd().equals(user.getPwd()) && existing.getDisplayName().equals(user.getDisplayName())) {
                return existing.getName() + "@" + existing.getDomain();
            }
            Log.info("User already exists with different data.");
            throw new WebApplicationException(Response.Status.CONFLICT);
        }

        return user.getName() + "@" + user.getDomain();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/{"+NAME+"}")
    @Override
    public User getUser(@PathParam(NAME) String name, @QueryParam(PWD) String pwd) {
        Log.info("getUser : name = " + name + "; pwd = " + pwd);
        // Check if parameters are valid
        if (name == null || pwd == null) {
            Log.info("Name or password null.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        var user = users.get(name);

        // Check if user exists and password matches
        if (user == null || !user.getPwd().equals(pwd)) {
            Log.info("User does not exist or password is incorrect.");
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        return user;
    }


    @PUT
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/{"+NAME+"}")
    @Override
    public User updateUser(@PathParam(NAME) String name, @QueryParam(PWD) String pwd, User info) {
        Log.info("updateUser : name = " + name + "; pwd = " + pwd + " ; info = " + info);
        User user;
        if ((user = getUser(name,pwd)) != null){
            users.replace(name,info);
            return user;
        }
        throw new WebApplicationException(Response.Status.NOT_IMPLEMENTED);
    }

    @DELETE
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/{"+NAME+"}")
    @Override
    public User deleteUser(@PathParam(NAME) String name, @QueryParam(PWD) String pwd) {
        Log.info("deleteUser : name = " + name + "; pwd = " + pwd);
        if (name == null || pwd == null) {
            Log.info("Name or password null.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User var;
        if ((var = users.get(name)) != null){
            users.remove(name,var);
            return var;
        }
        throw new WebApplicationException(Response.Status.NOT_IMPLEMENTED);
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes({MediaType.APPLICATION_JSON})
    @Path("/{"+NAME+"}")
    @Override
    public List<User> searchUsers(@PathParam(NAME) String name, @QueryParam(PWD) String pwd, String pattern) {
        Log.info("searchUsers : name = " + name + "; pwd = " + pwd + "; pattern = " + pattern);
        if (getUser(name,pwd) != null){
            if (pattern == null){
                return (List<User>) users.values();
            }
            Collection<User> list = users.values();
            List<User> usersList = new ArrayList<>();
            for (User user : list){
                if (user.getPwd().contains(pattern)){
                    user.setPwd(null);
                    usersList.add(user);
                }
            }
            return usersList;
        }
        throw new WebApplicationException(Response.Status.NOT_IMPLEMENTED);
    }
}
