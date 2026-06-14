package com.jvm_thread_analyzer.example;

import javax.management.MBeanServerConnection;
import javax.management.remote.JMXConnector;
import javax.management.remote.JMXConnectorFactory;
import javax.management.remote.JMXServiceURL;
import java.io.IOException;
import java.net.MalformedURLException;

public class pipeline {
    public static MBeanServerConnection pipe(String ConnAddr) throws IOException {
        //network object host port evertyhing
        JMXServiceURL jmxServer = new JMXServiceURL(ConnAddr);
        //creating the onnection
        JMXConnector connector = JMXConnectorFactory.connect(jmxServer);
        return connector.getMBeanServerConnection();

    }
}
