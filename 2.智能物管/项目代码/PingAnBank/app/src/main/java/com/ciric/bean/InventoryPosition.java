package com.ciric.bean;

public class InventoryPosition {
	private String position;
	private String unscanNumber;
	private boolean isSelected;
	public String getPosition() {
		return position;
	}
	public void setPosition(String position) {
		this.position = position;
	}
	public boolean isSelected() {
		return isSelected;
	}
	public void setSelected(boolean isSelected) {
		this.isSelected = isSelected;
	}
	public String getUnscanNumber() {
		return unscanNumber;
	}
	public void setUnscanNumber(String unscanNumber) {
		this.unscanNumber = unscanNumber;
	}
}
