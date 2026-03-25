package sd2526.trab.server.resources;

import jakarta.inject.Singleton;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.hibernate.NonUniqueObjectException;
import org.hibernate.StaleObjectStateException;
import org.hibernate.TransientObjectException;
import sd2526.trab.api.User;
import sd2526.trab.api.rest.RestUsers;
import sd2526.trab.server.persistence.Hibernate;

import javax.swing.text.html.parser.Entity;
import java.lang.reflect.Executable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

@Singleton
public class UsersResource implements RestUsers {
    private final Hibernate hibernate;
    public static Logger Log = Logger.getLogger(UsersResource.class.getName());

    public UsersResource() {
        hibernate = Hibernate.getInstance();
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
        if (!user.getDomain().equals(System.getProperty("mydomain"))){
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        // Insert new user, checking if name already exists
        try {
            hibernate.persist(user);
        } catch (ConstraintViolationException e) {
            e.printStackTrace();
            Log.info("User already exists.");
            throw new WebApplicationException(Response.Status.CONFLICT);
        } catch (Exception x) {
            x.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }

        return user.getName() + "@" + user.getDomain();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Path("/{" + NAME + "}")
    @Override
    public User getUser(@PathParam(NAME) String name, @QueryParam(PWD) String pwd) {
        Log.info("getUser : name = " + name + "; pwd = " + pwd);
        // Check if parameters are valid
        if (name == null || pwd == null) {
            Log.info("Name or password null.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User user = null;
        try {
            user = hibernate.get(User.class, name);
        } catch (Exception x) {
            x.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }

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
    @Path("/{" + NAME + "}")
    @Override
    public User updateUser(@PathParam(NAME) String name, @QueryParam(PWD) String pwd, User info) {
        Log.info("updateUser : name = " + name + "; pwd = " + pwd + " ; info = " + info);
        if (name == null || pwd == null) {
            Log.info("Name or Password is null.");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        if (info.getName() == null || info.getPwd() == null || info.getDomain() == null || info.getDisplayName() == null) {
            Log.info("Some Info Credentials may be null");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User existingUser = getUser(name,pwd);
        if (existingUser == null){
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        existingUser.setDisplayName(info.getDisplayName());
        existingUser.setPwd(info.getPwd());
            try {
                hibernate.update(info);
                return existingUser;
            } catch (StaleObjectStateException s) {
                Log.info("Data changed while updating");
                s.printStackTrace();
                throw new WebApplicationException(Response.Status.CONFLICT);
            } catch (TransientObjectException t) {
                Log.info("Object does not exist in the database");
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            } catch (ConstraintViolationException c) {
                Log.info("Object does not meet constraints of the database");
                throw new WebApplicationException(Response.Status.CONFLICT);
            } catch (Exception x) {
                x.printStackTrace();
                throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
            }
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
        if ((var = getUser(name,pwd)) != null){
        try {
            hibernate.delete(var);
        } catch (ConstraintViolationException c){
            c.printStackTrace();
            Log.info("Variable does not meet the database constraints");
            throw new WebApplicationException(Response.Status.CONFLICT);
        } catch (TransientObjectException t){
            t.printStackTrace();
            Log.info("User does not Exist in the database");
        } catch (Exception x){
            x.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
            return var;
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes({MediaType.APPLICATION_JSON})
    @Path("/search")
    @Override
    public List<User> searchUsers(@PathParam(NAME) String name, @QueryParam(PWD) String pwd, String pattern) {
        Log.info("searchUsers : name = " + name + "; pwd = " + pwd + "; pattern = " + pattern);
        if (name == null || pwd == null || pattern == null){
            Log.info("Name, Password or Pattern is null");
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User var;
        if ((var = getUser(name,pwd)) != null){
            try {
                List<User> list = hibernate.jpql("SELECT u FROM User u WHERE u.name LIKE '%" + pattern +
                        "%'",User.class);
                return list;
            } catch (Exception e){
                e.printStackTrace();
                throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
            }
        }
        throw new WebApplicationException(Response.Status.UNAUTHORIZED);
    }
}
