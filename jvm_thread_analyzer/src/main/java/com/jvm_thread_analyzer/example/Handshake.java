package com.jvm_thread_analyzer.example;

import com.sun.tools.attach.*;
import java.io.IOException;
import java.util.Properties;

public class Handshake {
    public static String hand(String Pid) throws IOException, AttachNotSupportedException {


        VirtualMachine vm = VirtualMachine.attach(Pid);

        Properties agentProperties = vm.getAgentProperties();
        String connAddress = agentProperties.getProperty("com.sun.management.jmxremote.localConnectorAddress");


        if (connAddress == null) {


            vm.startLocalManagementAgent();

            agentProperties = vm.getAgentProperties();
            connAddress = agentProperties.getProperty("com.sun.management.jmxremote.localConnectorAddress");
        }

        vm.detach();
        return connAddress;
    }
}