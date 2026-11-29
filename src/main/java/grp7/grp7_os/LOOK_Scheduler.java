package grp7.grp7_os;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Algorithm: Look 
 * Made By Arwhil Antonio Estorninos
 */

/**
 * LOOK disk scheduling.
 *
 * The head moves in one direction, servicing requests along the way, and goes
 * only as far as the LAST request in that direction (not to the disk's end,
 * which is what SCAN does). Then it reverses and services the rest.
 *
 * Conventions (document these for the group):
 *  - Requests exactly at the head position are serviced first (distance 0).
 *  - Duplicate requests are each serviced, back to back (distance 0).
 *  - Results are exposed as public fields, like PNP_Scheduler.
 *  - ganttBlocks uses the repo's "Label,Start,End" format, e.g. "Seek,53,65".
 */
public class LOOK_Scheduler {

    // Outputs (read from the GUI after calling calculate)
    public ArrayList<Integer> serviceOrder = new ArrayList<>();   // cylinders, in order serviced
    public ArrayList<Integer> seekDistances = new ArrayList<>();  // distance moved for each request
    public int totalHeadMovement;
    public double avgSeekDistance;

    private int current; // current head position while simulating

    public void calculate(int[] requests, int head, boolean movingUp) {
        // reset so the same object can be reused
        serviceOrder.clear();
        seekDistances.clear();
        totalHeadMovement = 0;
        avgSeekDistance = 0;

        if (requests == null || requests.length == 0) {
            return; // no requests; nothing to do.
        }

        ArrayList<Integer> atHead = new ArrayList<>();
        ArrayList<Integer> lower = new ArrayList<>(); // below the head
        ArrayList<Integer> upper = new ArrayList<>(); // above the head

        //split inputte requests into upper and lower
        for (int r : requests) {
            if (r == head) atHead.add(r);
            else if (r < head) lower.add(r);
            else upper.add(r);
        }
        // sort split queues into ascending and descending respectively
        Collections.sort(upper);                              // ascending
        Collections.sort(lower, Collections.reverseOrder());  // descending (nearest first)

        //start servicing requests
        current = head;
        for (int r : atHead) service(r);

        if (movingUp) { //if moving up
            for (int r : upper) service(r);
            for (int r : lower) service(r); // reverse at the last upper request
        } else {        //if moving down
            for (int r : lower) service(r);
            for (int r : upper) service(r); // reverse at the last lower request
        }

        avgSeekDistance = (double) totalHeadMovement / requests.length;
    }

    // Move the head to the target and record the move.
    private void service(int target) {
        int dist = Math.abs(target - current); //calcuate distance between current head an target
        serviceOrder.add(target); //track target request to service order
        seekDistances.add(dist); //track the seek distance
        totalHeadMovement += dist; //add to total headmovement
        current = target; //move head to target position
    }

    // Test method
    public static void main(String[] args) {
        int[] requests = {98, 183, 37, 122, 14, 124, 65, 67};
        int head = 53;
        boolean movingUp = true;

        LOOK_Scheduler s = new LOOK_Scheduler();
        s.calculate(requests, head, movingUp);

        System.out.println("Order:   " + s.serviceOrder);
        System.out.println("Moves:   " + s.seekDistances);
        System.out.println("Total:   " + s.totalHeadMovement);
        System.out.println("Average: " + s.avgSeekDistance);
    }
}
