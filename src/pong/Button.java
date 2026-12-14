package pong;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

public class Button {
	
	private Rectangle2D.Double rectangle;
	private String text;

	public Button(double x, double y, double width, double height, String text) {
		rectangle=new Rectangle2D.Double(x, y, width, height);
		this.text=text;
	}
	
	public boolean contains(double x, double y) {
		return rectangle.contains(x, y);
	}
	
	public void draw(Graphics2D g2, Font font, Color color, Color backgroundColor, double x, double y) {
		if (!contains(x, y)) {
			g2.setColor(color);
		} else {
			g2.setColor(color);
			g2.fill(rectangle);
			g2.setColor(backgroundColor);
		}
		g2.draw(rectangle);
		g2.setFont(font);
		FontMetrics fm=g2.getFontMetrics();
		int textWidth=fm.stringWidth(text);
		int textX=(int)(rectangle.getX()+((rectangle.getWidth()-textWidth))/2);
		int textY=(int)(rectangle.getY()+((rectangle.getHeight()-fm.getHeight())/2)+fm.getAscent());
		g2.drawString(text, textX, textY);
		
	}
	
	public void setBounds(double x, double y, double width, double height) {
		rectangle=new Rectangle2D.Double(x, y, width, height);
	}
	
	public String getText() {
		return text;
	}
	
}
