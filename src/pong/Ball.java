package pong;

import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.geom.Rectangle2D;

public class Ball {
	
	private double x, y;
	private double veloX, veloY;
	private final double size;
	private static final double maxTilt = Math.toRadians(12);
	private static final double maxOut = Math.toRadians(50);

	public Ball(double x, double y, double veloX, double size) {
		this.x = x;
		this.y = y;
		this.veloX = veloX;
		veloY = 0;
		this.size = size;
	}
	
	public void draw(Graphics2D g2) {
		g2.setColor(Color.WHITE);
		g2.fill(getBounds());
	}
	
	public Rectangle2D.Double getBounds() {
		return new Rectangle2D.Double(x, y, size, size);
	}
	
	public void move() {
		x+=veloX;
		y+=veloY;
	}
	
	public void accelerate(double accel) {
		double speed=Math.sqrt(veloX*veloX+veloY*veloY);
		double scale=(speed+accel)/speed;
		if (speed<=20) {
		veloX*=scale;
		veloY*=scale;
		} 
	}
	
	public void stop() {
		veloX=0;
		veloY=0;
	}
	
	public void reverseX() {
		veloX*=-1;
	}
	
	public void reverseY() {
		veloY*=-1;
	}
	
	public static double clamp(double low, double value, double high) {
		return Math.max(low, Math.min(value, high));
	}
	
	public void bounceOff(Paddle paddle) {
		double offset = clamp(-1, ((y+size/2)-paddle.getY())/(paddle.getHeight()/2), 1);
		double tilt = offset*maxTilt;
		double sign = -Math.signum(veloX);
		double nx = (sign)*(Math.cos(tilt));
		double ny = (Math.sin(tilt));
		double dot = veloX*nx+veloY*ny;
		veloX = veloX - 2*dot*nx;
		veloY = veloY - 2*dot*ny;
		double speed = Math.sqrt(veloX*veloX+veloY*veloY);
		double angle = Math.atan2(veloY, sign*veloX);
		angle = clamp(-maxOut, angle, maxOut);
		veloX = sign*speed * Math.cos(angle);
		veloY = speed * Math.sin(angle);
		if (sign==-1) {
		x = paddle.getX() - size;
		} else if (sign==1) {
			x = paddle.getX() + paddle.getWidth();
		}
	}
	
	public double getX() {
		return x;
	}
	
	public double getY() {
		return y;
	}
	
	public double getSize() {
		return size;
	}
	
	public double getVeloX() {
		return veloX;
	}
	
	public double getVeloY() {
		return veloY;
	}
	
	public void setX(double x) {
		this.x=x;
	}
	
	public void setY(double y) {
		this.y=y;
	}
	
	public void setVeloX(double veloX) {
		this.veloX=veloX;
	}
	
	public void setVeloY(double veloY) {
		this.veloY=veloY;
	}
}
