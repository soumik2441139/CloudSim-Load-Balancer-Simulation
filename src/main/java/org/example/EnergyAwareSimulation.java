package org.example;

import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.brokers.DatacenterBrokerSimple;
import org.cloudsimplus.datacenters.DatacenterSimple;
import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.hosts.HostSimple;
import org.cloudsimplus.resources.Pe;
import org.cloudsimplus.resources.PeSimple;
import org.cloudsimplus.schedulers.vm.VmSchedulerTimeShared;
import org.cloudsimplus.vms.Vm;
import org.cloudsimplus.vms.VmSimple;

import java.util.ArrayList;
import java.util.List;

public class EnergyAwareSimulation {

    public static void main(String[] args) {

        CloudSimPlus simulation = new CloudSimPlus();

        // Create Hosts (simulate data center)
        List<Host> hostList = new ArrayList<>();

        for(int i = 0; i < 3; i++) {
            List<Pe> peList = new ArrayList<>();
            peList.add(new PeSimple(1000));
            peList.add(new PeSimple(1000));

            Host host = new HostSimple(8000, 16000, 1000000, peList);
            host.setVmScheduler(new VmSchedulerTimeShared());

            hostList.add(host);
        }

        DatacenterSimple datacenter = new DatacenterSimple(simulation, hostList);

        DatacenterBrokerSimple broker = new DatacenterBrokerSimple(simulation);

        // Create VM
        Vm vm = new VmSimple(1000, 2);
        vm.setRam(2048).setBw(1000).setSize(10000);

        broker.submitVm(vm);

        simulation.start();

        System.out.println("Energy-aware Simulation finished.");
        System.out.println("Total Hosts: " + hostList.size());
    }
}