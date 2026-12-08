package com.acme.cxf;

import com.acme.cxf.api.HelloService;
import com.acme.cxf.impl.HelloServiceImpl;
import com.acme.cxf.model.Person;
import com.acme.cxf.security.UTPasswordCallback;
import org.apache.cxf.endpoint.Client;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.frontend.ClientProxy;
import org.apache.cxf.jaxws.JaxWsProxyFactoryBean;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.apache.cxf.ws.security.wss4j.WSS4JInInterceptor;
import org.apache.cxf.ws.security.wss4j.WSS4JOutInterceptor;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HelloServiceIntegrationTest {

    @Test
    void testUnsecuredEndpointSayHelloAndFindPerson() {
        String address = "http://localhost:18080/services/hello";
        JaxWsServerFactoryBean serverFactory = new JaxWsServerFactoryBean();
        serverFactory.setServiceClass(HelloServiceImpl.class);
        serverFactory.setAddress(address);
        Server server = serverFactory.create();

        try {
            JaxWsProxyFactoryBean clientFactory = new JaxWsProxyFactoryBean();
            clientFactory.setServiceClass(HelloService.class);
            clientFactory.setAddress(address);
            HelloService client = (HelloService) clientFactory.create();

            assertEquals("Bonjour, Moad", client.sayHello("Moad"));
            Person p = client.findPersonById("P-777");
            assertNotNull(p);
            assertEquals("P-777", p.getId());
            assertEquals("Ada Lovelace", p.getName());
            assertEquals(36, p.getAge());
        } finally {
            server.stop();
            server.destroy();
        }
    }

    @Test
    void testSecuredEndpointWithUsernameToken() {
        String address = "http://localhost:18081/services/hello-secure";
        Map<String, Object> inProps = new HashMap<>();
        inProps.put("action", "UsernameToken");
        inProps.put("passwordType", "PasswordText");
        inProps.put("passwordCallbackRef", new UTPasswordCallback(Map.of("student", "secret123")));

        JaxWsServerFactoryBean serverFactory = new JaxWsServerFactoryBean();
        serverFactory.setServiceClass(HelloServiceImpl.class);
        serverFactory.setAddress(address);
        Server server = serverFactory.create();
        server.getEndpoint().getInInterceptors().add(new WSS4JInInterceptor(inProps));

        try {
            // 1. Call without token -> should fail
            JaxWsProxyFactoryBean unauthFactory = new JaxWsProxyFactoryBean();
            unauthFactory.setServiceClass(HelloService.class);
            unauthFactory.setAddress(address);
            HelloService unauthClient = (HelloService) unauthFactory.create();
            assertThrows(Exception.class, () -> unauthClient.sayHello("Hacker"));

            // 2. Call with valid UsernameToken -> should succeed
            JaxWsProxyFactoryBean authFactory = new JaxWsProxyFactoryBean();
            authFactory.setServiceClass(HelloService.class);
            authFactory.setAddress(address);
            HelloService authClient = (HelloService) authFactory.create();

            Map<String, Object> outProps = new HashMap<>();
            outProps.put("action", "UsernameToken");
            outProps.put("user", "student");
            outProps.put("passwordType", "PasswordText");
            outProps.put("passwordCallbackRef", new UTPasswordCallback(Map.of("student", "secret123")));
            Client cxfClient = ClientProxy.getClient(authClient);
            cxfClient.getOutInterceptors().add(new WSS4JOutInterceptor(outProps));

            assertEquals("Bonjour, Student", authClient.sayHello("Student"));
        } finally {
            server.stop();
            server.destroy();
        }
    }
}
