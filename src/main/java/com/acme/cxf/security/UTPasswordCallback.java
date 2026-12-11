package com.acme.cxf.security;

import org.apache.wss4j.common.ext.WSPasswordCallback;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;
import java.io.IOException;
import java.util.Map;

/** Supplies demo credentials to WSS4J. Replace this in production with a secret store. */
public class UTPasswordCallback implements CallbackHandler {
    private final Map<String, String> users;

    public UTPasswordCallback(Map<String, String> users) {
        this.users = Map.copyOf(users);
    }

    @Override
    public void handle(Callback[] callbacks) throws IOException, UnsupportedCallbackException {
        for (Callback callback : callbacks) {
            if (!(callback instanceof WSPasswordCallback passwordCallback)) {
                throw new UnsupportedCallbackException(callback, "Unsupported WS-Security callback");
            }
            String password = users.get(passwordCallback.getIdentifier());
            if (password == null) {
                throw new IOException("Unknown WS-Security user");
            }
            passwordCallback.setPassword(password);
        }
    }
}
