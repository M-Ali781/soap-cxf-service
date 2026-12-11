package com.acme.cxf.impl;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.model.Person;
import jakarta.jws.WebService;

import java.util.Map;

@WebService(
        serviceName = "HelloService",
        portName = "HelloServicePort",
        endpointInterface = "com.acme.cxf.api.HelloService",
        targetNamespace = HelloService.NAMESPACE
)
public class HelloServiceImpl implements HelloService {
    private static final Map<String, Person> PEOPLE = Map.of(
            "1", new Person("1", "Ada Lovelace", 36),
            "2", new Person("2", "Alan Turing", 41),
            "3", new Person("3", "Grace Hopper", 85)
    );

    @Override
    public String sayHello(String name) {
        String recipient = name == null || name.isBlank() ? "inconnu" : name.trim();
        return "Bonjour, " + recipient;
    }

    @Override
    public Person findPersonById(String id) {
        return id == null ? null : PEOPLE.get(id.trim());
    }
}
