package pong;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.geom.Rectangle2D;

public class Paddle {

	private double x, y;
	private final double width, height;
	
	public Paddle(double x, double y, double width, double height) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
	}
	
	public void draw(Graphics2D g2) {
		g2.setColor(Color.WHITE);
		g2.fill(getBounds());
	}
	
	public Rectangle2D.Double getBounds() {
		return new Rectangle2D.Double(x, y-height/2, width, height);
	}
	
	public double getX() {
		return x;
	}
	public double getY() {
		return y;
	}
	
	public double getWidth() {
		return width;
	}
	
	public double getHeight() {
		return height;
	}
	
	public void setX(double x) {
		this.x = x;
	}
	
	public void setY(double y) {
		this.y = y;
	}

}
