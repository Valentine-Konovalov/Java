package com.example.tiergamer.dto;

public class MoveItemRequest {
    private Long targetColumnId;
    private int targetPosition;

    public MoveItemRequest() {}

    public Long getTargetColumnId() { return targetColumnId; }
    public void setTargetColumnId(Long targetColumnId) { this.targetColumnId = targetColumnId; }
    public int getTargetPosition() { return targetPosition; }
    public void setTargetPosition(int targetPosition) { this.targetPosition = targetPosition; }
}
