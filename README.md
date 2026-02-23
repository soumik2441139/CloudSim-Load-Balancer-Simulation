Below is an upgraded **README.md** with clear architecture and algorithm diagrams (in Markdown using Mermaid).
GitHub supports Mermaid automatically.

You can replace your current README with this.

---

# CloudSim Load Balancer Simulation (Greedy vs Round Robin)

## Overview

This project implements and compares two load balancing strategies using **CloudSim Plus 8.0.0**:

* Round Robin
* Greedy (Least Loaded First)

The goal is to evaluate task distribution across Virtual Machines (VMs) using **Makespan** as the primary performance metric.

---

# System Architecture

```mermaid
flowchart TD
    A[CloudSimPlus Simulation] --> B[Datacenter]
    B --> C[Host]
    C --> D[VM 1]
    C --> E[VM 2]
    D --> F[Cloudlets]
    E --> F
    F --> G[Execution & Metrics]
```

### Flow Explanation

1. CloudSim initializes simulation
2. Datacenter is created
3. Host contains Processing Elements (PEs)
4. VMs are allocated to Host
5. Cloudlets are assigned to VMs
6. Execution metrics (Makespan) are calculated

---

# Load Balancing Logic

## Round Robin Strategy

```mermaid
flowchart LR
    C1[Cloudlet 1] --> VM1
    C2[Cloudlet 2] --> VM2
    C3[Cloudlet 3] --> VM1
    C4[Cloudlet 4] --> VM2
```

* Tasks assigned sequentially
* Simple distribution
* Ignores workload size

---

## Greedy (Least Loaded) Strategy

```mermaid
flowchart TD
    A[New Cloudlet] --> B{Check VM Loads}
    B -->|Lowest Load| C[Assign to VM]
    C --> D[Update VM Load]
```

* Tracks current load per VM
* Assigns next task to least loaded VM
* Aims to minimize total completion time

---

# VM–Cloudlet Binding Model

```mermaid
sequenceDiagram
    participant Broker
    participant VM
    participant Cloudlet

    Broker->>VM: Submit VM List
    Broker->>Cloudlet: Submit Cloudlet List
    Broker->>VM: Bind Cloudlet
    VM->>Cloudlet: Execute
    Cloudlet->>Broker: Return Result
```

---

# Performance Metric

## Makespan

```
Makespan = max(Cloudlet Finish Time)
```

Represents total time required to complete all submitted Cloudlets.

---

# Project Structure

```
src/main/java/org/example/
    ├── LoadBalancingSimulation.java
    ├── AutoScalingSimulation.java
    └── EnergyAwareSimulation.java
```

---

# How to Run

1. Clone repository
2. Open in IntelliJ as Maven project
3. Run `LoadBalancingSimulation.java`

---

# Key Concepts Demonstrated

* CloudSim Plus simulation lifecycle
* VM allocation
* Custom Cloudlet binding
* Load tracking
* Performance comparison




