package com.acme.cxf.client;

import com.acme.cxf.api.HelloService;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;

import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;
import org.apache.wss4j.common.ext.WSPasswordCallback;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Small Java client for both endpoints; start SecureServer first. */
public final class HelloClient {
    private HelloClient() { }

    public static void main(String[] args) {
        String baseAddress = args.length > 0 ? args[0] : "http://localhost:8080/services/hello";
        boolean secure = baseAddress.endsWith("hello-secure");

        JaxWsProxyFactoryBean factory = new JaxWsProxyFactoryBean();
        factory.setServiceClass(HelloService.class);
        factory.setAddress(baseAddress);
        HelloService service = (HelloService) factory.create();

        if (secure) {
            Client client = ClientProxy.getClient(service);
            Map<String, Object> properties = new HashMap<>();
            properties.put("action", "UsernameToken");
            properties.put("user", "student");
            properties.put("passwordType", "PasswordText");
            properties.put("passwordCallbackRef", (CallbackHandler) callbacks -> {
                for (Callback callback : callbacks) {
                    if (callback instanceof WSPasswordCallback passwordCallback) {
                        passwordCallback.setPassword("secret123");
                    } else {
                        throw new UnsupportedCallbackException(callback);
                    }
                }
            });
            client.getOutInterceptors().add(new WSS4JOutInterceptor(properties));
        }

        System.out.println(service.sayHello("Karim"));
        var person = service.findPersonById("1");
        if (person != null) {
            System.out.printf("Personne : %s — %s (%d ans)%n",
                    person.getId(), person.getName(), person.getAge());
        }
    }
}
