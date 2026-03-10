package sd2526.trab.server.resources;

import sd2526.trab.api.Message;
import sd2526.trab.api.rest.RestMessages;

import java.util.List;

public class MessagesResource implements RestMessages {
    @Override
    public String postMessage(String pwd, Message msg) {
        return "";
    }

    @Override
    public Message getMessage(String name, String mid, String pwd) {
        return null;
    }

    @Override
    public List<String> getMessages(String name, String pwd, String query) {
        return List.of();
    }

    @Override
    public void removeFromUserInbox(String name, String mid, String pwd) {

    }

    @Override
    public void deleteMessage(String name, String mid, String pwd) {

    }
}
