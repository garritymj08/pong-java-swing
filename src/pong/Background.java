package pong;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

public class Background {

	private final Color backgroundColor;
	private final Color lineColor;
	private final double dashWidth, dashHeight, borderThickness, dashGap;
	
	public Background(Color backgroundColor, Color lineColor, double dashWidth, double dashHeight, double borderThickness, double dashGap) {
		this.backgroundColor=backgroundColor;
		this.lineColor=lineColor;
		this.dashWidth=dashWidth;
		this.dashHeight=dashHeight;
		this.borderThickness=borderThickness;
		this.dashGap=dashGap;
	}
	
	public Color getLineColor() {
		return lineColor;
	}
	
	public double getBorderThickness() {
		return borderThickness;
	}
	
	public Color getBackgroundColor() {
		return backgroundColor;
	}
	
	public Background(Color backgroundColor, Color lineColor) {
		this(backgroundColor, lineColor, 6, 20, 8, 12);
	}
	
	public void draw(Graphics2D g2, int width, int height) {
		g2.setColor(backgroundColor);
		g2.fillRect(0, 0, width, height);
		
		g2.setColor(lineColor);
		Rectangle2D.Double topBorder = new Rectangle2D.Double(0, 0, width, borderThickness);
		Rectangle2D.Double bottomBorder = new Rectangle2D.Double(0, height-borderThickness, width, borderThickness);
		g2.fill(topBorder);
		g2.fill(bottomBorder);
		
		for (double y=borderThickness+2; y+dashHeight<height-borderThickness; y+=dashHeight+dashGap) {
			g2.fill(new Rectangle2D.Double(width/2-dashWidth/2, y, dashWidth, dashHeight));
		}
	}
	
}
