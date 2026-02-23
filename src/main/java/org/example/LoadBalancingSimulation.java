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

public class LoadBalancingSimulation {

    public static void main(String[] args) {

        CloudSimPlus simulation = new CloudSimPlus();

        DatacenterSimple datacenter = createDatacenter(simulation);

        DatacenterBrokerSimple broker = new DatacenterBrokerSimple(simulation);

        List<Vm> vmList = createVms(4);
        broker.submitVmList(vmList);

        List<Cloudlet> cloudletList = createCloudlets(40);

        // 🔹 Choose ONE algorithm at a time:

        assignCloudletsToLeastLoadedVm(cloudletList, vmList);
        // assignCloudletsRoundRobin(cloudletList, vmList);

        broker.submitCloudletList(cloudletList);

        simulation.start();

        printResults(broker.getCloudletFinishedList());
    }

    // ==============================
    // Datacenter Creation
    // ==============================

    private static DatacenterSimple createDatacenter(CloudSimPlus simulation) {

        List<Pe> peList = new ArrayList<>();
        peList.add(new PeSimple(1000));
        peList.add(new PeSimple(1000));

        Host host = new HostSimple(8000, 16000, 1000000, peList);
        host.setVmScheduler(new VmSchedulerSpaceShared());

        return new DatacenterSimple(simulation, List.of(host));
    }

    // ==============================
    // VM Creation
    // ==============================

    private static List<Vm> createVms(int number) {

        List<Vm> list = new ArrayList<>();

        for(int i = 0; i < number; i++) {
            Vm vm = new VmSimple(1000, 2);
            vm.setRam(2048).setBw(1000).setSize(10000);
            vm.setCloudletScheduler(new CloudletSchedulerSpaceShared());
            list.add(vm);
        }

        return list;
    }

    // ==============================
    // Cloudlet Creation
    // ==============================

    private static List<Cloudlet> createCloudlets(int number) {

        List<Cloudlet> list = new ArrayList<>();

        for(int i = 0; i < number; i++) {
            Cloudlet cloudlet = new CloudletSimple(10000 + i * 1000, 2);
            cloudlet.setSizes(1024);
            list.add(cloudlet);
        }

        return list;
    }

    // ==============================
    // Least Loaded Algorithm
    // ==============================

    private static void assignCloudletsToLeastLoadedVm(List<Cloudlet> cloudlets, List<Vm> vms) {

        double[] vmLoad = new double[vms.size()];

        for (Cloudlet cloudlet : cloudlets) {

            int leastLoadedIndex = 0;

            for (int i = 1; i < vms.size(); i++) {
                if (vmLoad[i] < vmLoad[leastLoadedIndex]) {
                    leastLoadedIndex = i;
                }
            }

            cloudlet.setVm(vms.get(leastLoadedIndex));
            vmLoad[leastLoadedIndex] += cloudlet.getLength();
        }
    }

    // ==============================
    // Round Robin Algorithm
    // ==============================

    private static void assignCloudletsRoundRobin(List<Cloudlet> cloudlets, List<Vm> vms) {

        int vmIndex = 0;

        for (Cloudlet cloudlet : cloudlets) {
            cloudlet.setVm(vms.get(vmIndex));
            vmIndex = (vmIndex + 1) % vms.size();
        }
    }

    // ==============================
    // Print Results
    // ==============================

    private static void printResults(List<Cloudlet> list) {

        System.out.println("\nCloudlet Results:");

        double makespan = list.stream()
                .mapToDouble(Cloudlet::getFinishTime)
                .max()
                .orElse(0);

        for(Cloudlet cl : list) {
            System.out.println(
                    "Cloudlet " + cl.getId() +
                            " | VM " + cl.getVm().getId() +
                            " | Start " + cl.getExecStartTime() +
                            " | Finish " + cl.getFinishTime()
            );
        }

        System.out.println("Makespan: " + makespan);
    }
}