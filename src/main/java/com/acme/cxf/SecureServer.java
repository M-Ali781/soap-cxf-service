package com.acme.cxf;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.impl.HelloServiceImpl;
import com.acme.cxf.security.UTPasswordCallback;
import org.apache.cxf.Bus;
import org.apache.cxf.BusFactory;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;

import java.util.HashMap;
import java.util.Map;

/** Publishes the regular endpoint and the UsernameToken-protected endpoint. */
public final class SecureServer {
    private SecureServer() { }

    public static void main(String[] args) {
        Bus bus = BusFactory.newInstance().createBus();
        BusFactory.setDefaultBus(bus);

        publish(bus, "http://localhost:8080/services/hello", false);
        publish(bus, "http://localhost:8080/services/hello-secure", true);

        System.out.println("SOAP service started.");
        System.out.println("WSDL:        http://localhost:8080/services/hello?wsdl");
        System.out.println("Secure WSDL: http://localhost:8080/services/hello-secure?wsdl");
        System.out.println("Press Ctrl+C to stop the server.");
    }

    private static void publish(Bus bus, String address, boolean secure) {
        JaxWsServerFactoryBean factory = new JaxWsServerFactoryBean();
        factory.setBus(bus);
        factory.setServiceClass(HelloServiceImpl.class);
        factory.setAddress(address);
        if (secure) {
            Map<String, Object> inProperties = new HashMap<>();
            inProperties.put("action", "UsernameToken");
            inProperties.put("passwordType", "PasswordText");
            inProperties.put("passwordCallbackRef",
                    new UTPasswordCallback(Map.of("student", "secret123")));
            factory.getInInterceptors().add(new WSS4JInInterceptor(inProperties));
        }
        Server server = factory.create();
        System.out.printf("Published %s endpoint at %s%n", secure ? "secure" : "public", address);
    }
}
