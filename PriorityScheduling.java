import java.util.Scanner;

class Process {
    int pid;
    int arrivalTime;
    int burstTime;
    int priority;

    int completionTime;
    int turnAroundTime;
    int waitingTime;

    public Process(int pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }
}

// Custom array-based Priority Queue
class ArrayPriorityQueue {
    private Process[] queue;
    private int size;
    private int capacity;

    public ArrayPriorityQueue(int capacity) {
        this.capacity = capacity;
        this.queue = new Process[capacity];
        this.size = 0;
    }

    // Insert a process into the queue
    public boolean enqueue(Process p) {
        if (size >= capacity) {
            System.out.println("Error: Priority queue is full.");
            return false;
        }

        queue[size] = p;
        size++;
        return true;
    }

    // Remove the highest-priority process
    public Process dequeue() {
        if (size == 0) {
            return null;
        }

        int highestPriorityIndex = 0;

        for (int i = 1; i < size; i++) {
            if (queue[i].priority < queue[highestPriorityIndex].priority) {
                highestPriorityIndex = i;
            } else if (
                queue[i].priority == queue[highestPriorityIndex].priority
                && queue[i].arrivalTime
                    < queue[highestPriorityIndex].arrivalTime
            ) {
                highestPriorityIndex = i;
            }
        }

        Process selectedProcess = queue[highestPriorityIndex];

        // Shift remaining elements to fill the gap
        for (int i = highestPriorityIndex; i < size - 1; i++) {
            queue[i] = queue[i + 1];
        }

        queue[size - 1] = null;
        size--;

        return selectedProcess;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}

public class PriorityScheduling {

    private static final int MIN_PROCESSES = 1;
    private static final int MAX_PROCESSES = 50;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("========================================");
        System.out.println("     CPU PRIORITY SCHEDULER");
        System.out.println("========================================");
        System.out.println("Scheduling Type: Non-Preemptive");
        System.out.println("Lower priority number = Higher priority");
        System.out.println("Allowed processes: " + MIN_PROCESSES
                + " to " + MAX_PROCESSES);
        System.out.println();

        int numberOfProcesses = readInt(
                scanner, "Enter the number of processes: ");

        if (numberOfProcesses < MIN_PROCESSES
                || numberOfProcesses > MAX_PROCESSES) {
            System.out.println(
                "Error: Number of processes must be between "
                + MIN_PROCESSES + " and " + MAX_PROCESSES + "."
            );
            scanner.close();
            return;
        }

        Process[] processes = new Process[numberOfProcesses];

        for (int i = 0; i < numberOfProcesses; i++) {
            System.out.println("\nEnter details for Process "
                    + (i + 1) + ":");

            int pid;

            while (true) {
                pid = readInt(scanner, "Process ID: ");

                if (pid <= 0) {
                    System.out.println(
                        "Error: Process ID must be positive.");
                    continue;
                }

                boolean duplicate = false;

                for (int j = 0; j < i; j++) {
                    if (processes[j].pid == pid) {
                        duplicate = true;
                        break;
                    }
                }

                if (duplicate) {
                    System.out.println(
                        "Error: Process ID already exists. "
                        + "Enter a unique ID.");
                } else {
                    break;
                }
            }

            int arrivalTime;

            while (true) {
                arrivalTime = readInt(scanner, "Arrival Time: ");

                if (arrivalTime < 0) {
                    System.out.println(
                        "Error: Arrival time cannot be negative.");
                } else {
                    break;
                }
            }

            int burstTime;

            while (true) {
                burstTime = readInt(scanner, "Burst Time: ");

                if (burstTime <= 0) {
                    System.out.println(
                        "Error: Burst time must be greater than zero.");
                } else {
                    break;
                }
            }

            int priority;

            while (true) {
                priority = readInt(
                    scanner,
                    "Priority (1 = highest priority): "
                );

                if (priority <= 0) {
                    System.out.println(
                        "Error: Priority must be a positive integer.");
                } else {
                    break;
                }
            }

            processes[i] = new Process(
                    pid, arrivalTime, burstTime, priority);
        }

        System.out.println("\nAll inputs are valid.");
        System.out.println("Starting CPU scheduling...\n");

        scheduleProcesses(processes);

        scanner.close();
    }

    // Reads an integer and rejects non-numeric input
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNext()) {
                System.out.println(
                    "\nError: No more input available.");
                System.exit(1);
            }

            if (scanner.hasNextInt()) {
                return scanner.nextInt();
            }

            System.out.println(
                "Error: Please enter a valid integer.");
            scanner.next(); // Discard invalid input
        }
    }

    public static void scheduleProcesses(Process[] processes) {
        int n = processes.length;

        // Sort processes by arrival time using Bubble Sort
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (processes[j].arrivalTime
                        > processes[j + 1].arrivalTime) {

                    Process temp = processes[j];
                    processes[j] = processes[j + 1];
                    processes[j + 1] = temp;
                }
            }
        }

        ArrayPriorityQueue readyQueue = new ArrayPriorityQueue(n);
        Process[] completedProcesses = new Process[n];

        int currentTime = 0;
        int completedCount = 0;
        int index = 0;

        while (completedCount < n) {

            // Add every process that has arrived
            while (index < n
                    && processes[index].arrivalTime <= currentTime) {

                readyQueue.enqueue(processes[index]);
                index++;
            }

            if (readyQueue.isEmpty()) {
                // CPU remains idle until the next arrival
                currentTime = processes[index].arrivalTime;
            } else {
                // Select the highest-priority available process
                Process currentProcess = readyQueue.dequeue();

                // Non-preemptive execution
                currentTime += currentProcess.burstTime;

                currentProcess.completionTime = currentTime;

                currentProcess.turnAroundTime =
                    currentProcess.completionTime
                    - currentProcess.arrivalTime;

                currentProcess.waitingTime =
                    currentProcess.turnAroundTime
                    - currentProcess.burstTime;

                completedProcesses[completedCount] = currentProcess;
                completedCount++;
            }
        }

        printResults(completedProcesses);
    }

    private static void printResults(Process[] processes) {
        int n = processes.length;

        // Sort output by Process ID
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (processes[j].pid > processes[j + 1].pid) {
                    Process temp = processes[j];
                    processes[j] = processes[j + 1];
                    processes[j + 1] = temp;
                }
            }
        }

        System.out.println("SCHEDULING RESULTS");
        System.out.println(
            "--------------------------------------------------------------------------"
        );

        System.out.printf(
            "%-5s %-10s %-10s %-10s %-15s %-15s %-10s%n",
            "PID", "Arrival", "Burst", "Priority",
            "Completion", "Turnaround", "Waiting"
        );

        System.out.println(
            "--------------------------------------------------------------------------"
        );

        double totalTAT = 0;
        double totalWT = 0;

        for (Process p : processes) {
            System.out.printf(
                "%-5d %-10d %-10d %-10d %-15d %-15d %-10d%n",
                p.pid, p.arrivalTime, p.burstTime, p.priority,
                p.completionTime, p.turnAroundTime, p.waitingTime
            );

            totalTAT += p.turnAroundTime;
            totalWT += p.waitingTime;
        }

        System.out.println(
            "--------------------------------------------------------------------------"
        );

        System.out.printf(
            "Average Turnaround Time: %.2f%n", totalTAT / n);
        System.out.printf(
            "Average Waiting Time: %.2f%n", totalWT / n);
    }
}