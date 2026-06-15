package com.hall.model;

/**
 * Model class representing a Room in the layered package structure.
 */
public class Room {
    private String roomNumber;
    private String block;
    private int capacity;
    private String status;

    public Room() {}

    public Room(String roomNumber, String block, int capacity, String status) {
        this.roomNumber = roomNumber;
        this.block = block;
        this.capacity = capacity;
        this.status = status;
    }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getBlock() { return block; }
    public void setBlock(String block) { this.block = block; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return roomNumber + " (" + block + ", Cap: " + capacity + ", " + status + ")";
    }
}
