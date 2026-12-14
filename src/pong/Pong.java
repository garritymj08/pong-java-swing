package pong;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.Timer;

public class Pong extends JComponent implements MouseMotionListener, MouseListener, KeyListener {

	private Paddle paddleUser = new Paddle(0, 400, 20, 100);
	private Paddle paddleAI = new Paddle(0, 400, 20, 100);
	private double speed, maxServeAngle;
	private Ball ball = new Ball(100, 100, speed, 17.5);
	private final int interval = 5;
	private final double dist = 62.5, veloAIMax = 1.5;
	private double veloAI, aiTarget, ballAccel=0.2, aiAccel, k;
	private int aiScore = 0, userScore = 0, timeScore = 0, rawTime = 0, scoreGap=20;
	private GameMode gameMode;
	private Difficulty difficulty;
	private GamePhase gamePhase = GamePhase.MENU;
	private final Font buttonFont = new Font("Monospaced", Font.BOLD, 50);
	private final Font scoreFont = new Font("Monospaced", Font.BOLD, 64);
	private final Font titleFont = new Font("Monospaced", Font.BOLD, 128);
	private final Font hintFont  = new Font("Monospaced", Font.PLAIN, 36);
	private long serveEnd, remaining;
	private Background background1 = new Background(Color.BLACK, Color.WHITE);
	private Color lineColor = background1.getLineColor();
	private Color backgroundColor = background1.getBackgroundColor();
	private int highScoreEndurance = 0;
	private ArrayList<Button> menuButtons = new ArrayList<>();
	private ArrayList<Button> gameOverButtons = new ArrayList<>();
	private ArrayList<Button> difficultyButtons = new ArrayList<>();
	private double paddingX=40, paddingY=0, mouseX, mouseY;
	private Button endurance = new Button(0, 0, 0, 0, "Endurance");
	private Button normal = new Button(0, 0, 0, 0, "Normal");
	private Button exit = new Button(0, 0, 0, 0, "Exit");
	private Button replay = new Button(0, 0, 0, 0, "Replay");
	private Button menu = new Button(0, 0, 0, 0, "Menu");
	private Button easy = new Button(0, 0, 0, 0, "Easy");
	private Button medium = new Button(0, 0, 0, 0, "Medium");
	private Button hard = new Button(0, 0, 0, 0, "Hard");
	private Button back = new Button(0, 0, 0, 0, "Back");
	private boolean testing = false;
	
	public static void main(String[] args) {
		JFrame frame = new JFrame();
		frame.setSize(1100, 700);
		frame.setTitle("Pong");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		Pong component = new Pong();
		frame.add(component);
		frame.setVisible(true);
		component.requestFocusInWindow();
	}
	
	public enum GamePhase {
		MENU, DIFFICULTY, SERVING, PLAYING, GAMEOVER
	}
	
	public enum GameMode {
		ENDURANCE, NORMAL
	}
	
	public enum Difficulty {
		EASY, MEDIUM, HARD
	}
	
	public Pong() {
		Timer timer = new Timer(interval, e -> update());
		timer.start();
		addMouseMotionListener(this);
		addMouseListener(this);
		addKeyListener(this);
		setFocusable(true);
		menuButtons.add(endurance);
		menuButtons.add(normal);
		menuButtons.add(exit);
		gameOverButtons.add(replay);
		gameOverButtons.add(menu);
		difficultyButtons.add(easy);
		difficultyButtons.add(medium);
		difficultyButtons.add(hard);
		difficultyButtons.add(back);
	}
	
	private boolean isMenu() {
		return gamePhase==GamePhase.MENU;
	}
	
	private boolean isDifficulty() {
		return gamePhase==GamePhase.DIFFICULTY;
	}
	
	private boolean isServing() {
		return gamePhase==GamePhase.SERVING;
	}
	
	private boolean isPlaying() {
		return gamePhase==GamePhase.PLAYING;
	}
	
	private boolean isGameOver() {
		return gamePhase==GamePhase.GAMEOVER;
	}
	
	private boolean isEndurance() {
		return gameMode==GameMode.ENDURANCE;
	}
	
	private boolean isNormal() {
		return gameMode==GameMode.NORMAL;
	}
	
	private void planVeloAI() {
		double aiRange = Math.random()*80 - 40;
		double range = getHeight()-ball.getSize()-2*background1.getBorderThickness();
		double distance = ball.getX()-(paddleAI.getX()+paddleAI.getWidth());
		double time = distance/Math.abs(ball.getVeloX());
		double rawPredictY = ball.getY()+(ball.getVeloY()*time)-background1.getBorderThickness();
		double predictY = rawPredictY%(2*range);
		if (predictY<0) {
			predictY = (predictY+2*range)%(2*range);
		}
		if (predictY>range) {
			predictY = 2*range-predictY;
		}
		aiTarget = Ball.clamp(paddleAI.getHeight()/2+background1.getBorderThickness(), (predictY + background1.getBorderThickness() + ball.getSize()/2 + aiRange), getHeight()-paddleAI.getHeight()/2-background1.getBorderThickness());
		veloAI = (aiTarget-paddleAI.getY())/time;
	}
	
	private void center() {
		ball.setX(getWidth()/2-ball.getSize()/2);
		ball.setY(getHeight()/2-ball.getSize()/2);
	}
	
	private void aiCenter() {
		aiTarget = getHeight()/2;
		if (isEndurance()) {
			veloAI = Math.signum(aiTarget-paddleAI.getY())*veloAIMax;
		}
	}
	
	private void reset() {
		paddleAI.setY(getHeight()/2);
		aiTarget=getHeight()/2;
		veloAI=0;
		paddleUser.setY(getHeight()/2);
		ball.stop();
		center();
	}
	
	private double aiAccelerate() {
		double paddleTravelDist = getHeight()-paddleAI.getHeight()-background1.getBorderThickness()*2;
		double crossingTime = (getWidth()-2*dist-ball.getSize())/speed;
		double acceleration = 4*paddleTravelDist/Math.pow(k*crossingTime, 2);
		return acceleration;
	}
	
	private void drawCentered(Graphics2D g2, String text, int y, Font font, Color color) {
		g2.setColor(color);
		g2.setFont(font);
		FontMetrics fm = g2.getFontMetrics();
		int textWidth = fm.stringWidth(text);
		int x = (getWidth() - textWidth) / 2;
		g2.drawString(text, x, y);
	}
	
	private void drawTrueCentered(Graphics2D g2, String text, Font font, Color color) {
		g2.setColor(color);
		g2.setFont(font);
		FontMetrics fm = g2.getFontMetrics();
		int textWidth = fm.stringWidth(text);
		int x = (getWidth()-textWidth)/2;
		int y = (getHeight()-fm.getHeight())/2+fm.getAscent();
		g2.drawString(text, x, y);
	}
	
	private void positionButtons(ArrayList<Button> buttons, double startY) {
		FontMetrics fm=getFontMetrics(buttonFont);
		int length=0;
		for (Button b : buttons) {
			if (fm.stringWidth(b.getText())>length) {
				length=fm.stringWidth(b.getText());
			}
		}
		double buttonHeight=fm.getHeight()+paddingY;
		double buttonWidth=length+paddingX;
		double buttonY=startY+buttonHeight/2;
		double buttonGap=3*buttonHeight/2;
		for (int i = 0; i < buttons.size(); i++) {
			buttons.get(i).setBounds(getWidth()/2-(buttonWidth/2), buttonY+i*buttonGap, buttonWidth, buttonHeight);
		}
	}
	
	public void update() {
		paddleUser.setX(getWidth() - dist);
		paddleAI.setX(dist-paddleAI.getWidth());
		switch (gamePhase) {
		case MENU:
			positionButtons(menuButtons, getHeight()/2-20);
			reset();
			break;
			
		case DIFFICULTY:
			positionButtons(difficultyButtons, getHeight()/2-110);
			reset();
			break;
		
		case SERVING:
			remaining = serveEnd - System.currentTimeMillis();
			if (remaining<=0) {
				gamePhase=GamePhase.PLAYING;
				serve();
			}
			break;
		
		case PLAYING:
			ball.move();
			if (isNormal()) {
					if (ball.getX()<=0) {
						userScore++;
						if (userScore<11&&aiScore<11) {
							startServe();
						} else {
							gamePhase=GamePhase.GAMEOVER;
						}
					}
					if (ball.getX()+ball.getSize()>=getWidth()) {
						aiScore++;
						if (userScore<11&&aiScore<11) {
							startServe();
						} else {
							gamePhase=GamePhase.GAMEOVER;
						}
					}
				if (ball.getVeloX()<0) {
					aiTarget = Ball.clamp(paddleAI.getHeight()/2+background1.getBorderThickness(), ball.getY()+ball.getSize()/2, getHeight()-paddleAI.getHeight()/2-background1.getBorderThickness());
				} else if (ball.getVeloX()>0) {
					aiTarget=getHeight()/2;
				}
				double distance = aiTarget-paddleAI.getY();
				double goalVeloAI = Math.signum(distance)*Math.pow(2*aiAccel*Math.abs(distance), 0.5);
				veloAI+=Ball.clamp(-aiAccel, goalVeloAI-veloAI, aiAccel);
			}
			if (isEndurance()) {
				rawTime++;
				timeScore=rawTime/5;
				if (ball.getX()+ball.getSize()>=getWidth()) {
					gamePhase=GamePhase.GAMEOVER;
					if (timeScore>highScoreEndurance) {
						highScoreEndurance=timeScore;
					}
				}
				if (ball.getX()<=0) {
					ball.reverseX();
				}
			}
			if (ball.getY()<background1.getBorderThickness()&&ball.getVeloY()<0) {
				ball.reverseY();
				ball.setY(background1.getBorderThickness());
			}
			if (ball.getY()+ball.getSize()>getHeight()-background1.getBorderThickness()&&ball.getVeloY()>0) {
				ball.reverseY();
				ball.setY(getHeight()-background1.getBorderThickness()-ball.getSize());
			}
			if (ball.getBounds().intersects(paddleUser.getBounds()) && ball.getVeloX()>0) {
				ball.bounceOff(paddleUser);
				if (isEndurance()) {
					ball.accelerate(ballAccel);
					planVeloAI();
				}
			}
			if (ball.getBounds().intersects(paddleAI.getBounds()) && ball.getVeloX()<0) {
				ball.bounceOff(paddleAI);
				if (isEndurance()) {
					aiCenter();
				}
			}
			if (isEndurance()&&Math.abs(paddleAI.getY()-aiTarget)<Math.abs(veloAI)) {
				veloAI=0;
			}
			paddleAI.setY(Ball.clamp(paddleAI.getHeight()/2+background1.getBorderThickness(), paddleAI.getY()+veloAI, getHeight()-paddleAI.getHeight()/2-background1.getBorderThickness()));
			break;
			
		case GAMEOVER:
			positionButtons(gameOverButtons, getHeight()/2);
			break;
		}
		repaint();
	}
	
	private void startServe() {
		reset();
		serveEnd = System.currentTimeMillis() + 3000;
		gamePhase = GamePhase.SERVING;
	}
	
	private void serve() {
		double serveAngle = Math.toRadians(Math.random()*maxServeAngle-maxServeAngle/2);
		ball.setVeloY(Math.sin(serveAngle)*speed);
		ball.setVeloX(Math.cos(serveAngle)*speed);
		if (isNormal()) {
			aiAccel=aiAccelerate();
		}
	}
	
	private void startGame() {
		rawTime = 0;
		timeScore = 0;
		aiScore=0;
		userScore=0;
		startServe();
	}
	
	private void drawGame(Graphics2D g2) {
		background1.draw(g2, getWidth(), getHeight());
		ball.draw(g2);
		paddleUser.draw(g2);
		paddleAI.draw(g2);
	}
	
	private void drawScore(Graphics2D g2, Color color) {
		g2.setColor(color);
		g2.setFont(scoreFont);
		if (isNormal()) {
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(Integer.toString(aiScore), getWidth()/2-scoreGap-fm.stringWidth(Integer.toString(aiScore)), (int)(background1.getBorderThickness()+50));
			g2.drawString(Integer.toString(userScore), getWidth()/2+scoreGap, (int)(background1.getBorderThickness()+50));
		} else if (isEndurance()) {
			g2.drawString(Integer.toString(timeScore), 20, (int)(background1.getBorderThickness()+50));
		}
	}
	
	private void drawScoreGameOver(Graphics2D g2, Color color) {
		g2.setColor(color);
		g2.setFont(titleFont);
		if (isNormal()) {
			FontMetrics fm = g2.getFontMetrics();
			drawCentered(g2, "|", getHeight()/2-50, titleFont, lineColor);
			g2.drawString(Integer.toString(aiScore), getWidth()/2-fm.stringWidth("|")/2-scoreGap-fm.stringWidth(Integer.toString(aiScore)), getHeight()/2-50);
			g2.drawString(Integer.toString(userScore), getWidth()/2+fm.stringWidth("|")/2+scoreGap, getHeight()/2-50);
		} else if (isEndurance()) {
			drawCentered(g2, Integer.toString(timeScore), getHeight()/2-50, titleFont, lineColor);
		}
	}
	
	private void drawOverlay(Graphics2D g2, int alpha) {
		g2.setColor(new Color(0, 0, 0, alpha));
		g2.fillRect(0, 0, getWidth(), getHeight());
	}
	
	private void drawMenuScreen(Graphics2D g2, Color color) {
		g2.setColor(color);
		drawCentered(g2, "PONG", 150, titleFont, lineColor);
		endurance.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
		normal.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
		exit.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
	}
	
	private void drawDifficultyScreen(Graphics2D g2, Color color) {
		g2.setColor(color);
		drawCentered(g2, "Choose your", 120, scoreFont, lineColor);
		drawCentered(g2, "difficulty:", 200, scoreFont, lineColor);
		easy.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
		medium.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
		hard.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
		back.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
	}
	
	private void drawGameOverScreen(Graphics2D g2, Color color) {
		g2.setColor(color);
		drawCentered(g2, "GAME OVER", 150, titleFont, lineColor);
		if (isEndurance()) {
			drawCentered(g2, "High Score: " + highScoreEndurance, 580, hintFont, lineColor);
		}
		replay.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
		menu.draw(g2, buttonFont, color, backgroundColor, mouseX, mouseY);
	}
	
	public void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g;
		
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		
		switch (gamePhase) {
		case MENU:
			drawGame(g2);
			drawOverlay(g2, 170);
			drawMenuScreen(g2, lineColor);
			break;
			
		case DIFFICULTY:
			drawGame(g2);
			drawOverlay(g2, 170);
			drawDifficultyScreen(g2, lineColor);
			break;
			
		case SERVING:
			drawGame(g2);
			drawOverlay(g2, 100);
			drawTrueCentered(g2, Integer.toString((int)Math.ceil(remaining/1000.0)), titleFont, lineColor);
			drawScore(g2, lineColor);
			break;
			
		case PLAYING:
			drawGame(g2);
			drawScore(g2, lineColor);
			break;
		
		case GAMEOVER:
			drawGame(g2);
			drawOverlay(g2, 122);
			drawScoreGameOver(g2, lineColor);
			drawGameOverScreen(g2, lineColor);
			break;
		}
	}
	
	@Override
	public void mouseDragged(MouseEvent e) {
		
	}
	@Override
	public void mouseMoved(MouseEvent e) {
		mouseX=e.getX();
		mouseY=e.getY();
		if (isServing()||isPlaying()) {
			paddleUser.setY(Ball.clamp(paddleUser.getHeight()/2+background1.getBorderThickness(), e.getY(), getHeight()-paddleUser.getHeight()/2-background1.getBorderThickness()));
		}
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		
	}

	@Override
	public void mousePressed(MouseEvent e) {
		double x = e.getX();
		double y = e.getY();
		if (isMenu()) {
			if (endurance.contains(x, y)) {
				gameMode=GameMode.ENDURANCE;
				gamePhase=GamePhase.DIFFICULTY;
			} else if (normal.contains(x, y)) {
				gameMode=GameMode.NORMAL;
				gamePhase=GamePhase.DIFFICULTY;
			} else if (exit.contains(x, y)) {
				System.exit(0);
			}
		} else if (isGameOver()) {
			if (replay.contains(x, y)) {
				startGame();
			} else if (menu.contains(x, y)) {
				gamePhase=GamePhase.MENU;
			}
		} else if (isDifficulty()) {
			if (easy.contains(x, y)) {
				difficulty=Difficulty.EASY;
				k=0.8;
				speed=5.5;
				maxServeAngle=40;
				startGame();
			} else if (medium.contains(x, y)) {
				difficulty=Difficulty.MEDIUM;
				k=0.75;
				speed=6.25;
				maxServeAngle=55;
				startGame();
			} else if (hard.contains(x, y)) {
				difficulty=Difficulty.HARD;
				k=0.7;
				speed=7;
				maxServeAngle=70;
				startGame();
			} else if (back.contains(x, y)) {
				gamePhase=GamePhase.MENU;
			}
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		
	}

	@Override
	public void mouseExited(MouseEvent e) {
		
	}

	@Override
	public void keyTyped(KeyEvent e) {
		
	}

	@Override
	public void keyPressed(KeyEvent e) {
		if (testing&&(isPlaying()||isServing())) {
			if (e.getKeyCode()==KeyEvent.VK_1) {
				aiScore++;
			} else if (e.getKeyCode()==KeyEvent.VK_2) {
				userScore++;
			}
		}
	}

	@Override
	public void keyReleased(KeyEvent e) {
		
	}
}
