package org.example;

import org.cloudsimplus.core.CloudSimPlus;
import org.cloudsimplus.brokers.DatacenterBrokerSimple;
import org.cloudsimplus.datacenters.DatacenterSimple;
import org.cloudsimplus.hosts.Host;
import org.cloudsimplus.hosts.HostSimple;
import org.cloudsimplus.resources.Pe;
import org.cloudsimplus.resources.PeSimple;
import org.cloudsimplus.schedulers.vm.VmSchedulerSpaceShared;
import org.cloudsimplus.schedulers.cloudlet.CloudletSchedulerSpaceShared;
import org.cloudsimplus.vms.Vm;
import org.cloudsimplus.vms.VmSimple;
import org.cloudsimplus.cloudlets.Cloudlet;
import org.cloudsimplus.cloudlets.CloudletSimple;

import java.util.ArrayList;
import java.util.List;

public class AutoScalingSimulation {

    public static void main(String[] args) {

        CloudSimPlus simulation = new CloudSimPlus();

        // Create Host
        List<Pe> peList = new ArrayList<>();
        peList.add(new PeSimple(1000));
        peList.add(new PeSimple(1000));

        Host host = new HostSimple(8000, 16000, 1000000, peList);
        host.setVmScheduler(new VmSchedulerSpaceShared());

        DatacenterSimple datacenter = new DatacenterSimple(simulation, List.of(host));

        DatacenterBrokerSimple broker = new DatacenterBrokerSimple(simulation);

        // Create initial VM
        Vm vm1 = new VmSimple(1000, 2);
        vm1.setRam(2048).setBw(1000).setSize(10000);
        vm1.setCloudletScheduler(new CloudletSchedulerSpaceShared());

        broker.submitVm(vm1);

        // Create many Cloudlets (heavy load)
        List<Cloudlet> cloudletList = new ArrayList<>();

        for(int i = 0; i < 10; i++) {
            Cloudlet cloudlet = new CloudletSimple(10000, 2);
            cloudlet.setSizes(1024);
            cloudletList.add(cloudlet);
        }

        broker.submitCloudletList(cloudletList);

        // Auto-scaling logic (simple condition)
        if(cloudletList.size() > 5) {
            Vm vm2 = new VmSimple(1000, 2);
            vm2.setRam(2048).setBw(1000).setSize(10000);
            vm2.setCloudletScheduler(new CloudletSchedulerSpaceShared());

            broker.submitVm(vm2);
            System.out.println("Auto-scaling triggered: New VM added.");
        }

        simulation.start();

        System.out.println("AutoScaling Simulation finished.");
    }
}