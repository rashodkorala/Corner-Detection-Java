import java.awt.*;
import java.awt.event.*;
import java.awt.image.*;
import java.io.*;
import javax.imageio.*;
import javax.swing.*;


// Main class
public class CornerDetection extends Frame implements ActionListener {
	BufferedImage input;
	int width, height;
	double sensitivity=.1;
	int threshold=20;
	ImageCanvas source, target;
	CheckboxGroup metrics = new CheckboxGroup();
	// Constructor
	public CornerDetection(String name) {
		super("Corner Detection");
		// load image
		try {
			input = ImageIO.read(new File(name));
		}
		catch ( Exception ex ) {
			ex.printStackTrace();
		}
		width = input.getWidth();
		height = input.getHeight();
		// prepare the panel for image canvas.
		Panel main = new Panel();
		source = new ImageCanvas(input);
		target = new ImageCanvas(width, height);
		main.setLayout(new GridLayout(1, 2, 10, 10));
		main.add(source);
		main.add(target);
		// prepare the panel for buttons.
		Panel controls = new Panel();
		Button button = new Button("Derivatives");
		button.addActionListener(this);
		controls.add(button);
		// Use a slider to change sensitivity
		JLabel label1 = new JLabel("sensitivity=" + sensitivity);
		controls.add(label1);
		JSlider slider1 = new JSlider(1, 25, (int)(sensitivity*100));
		slider1.setPreferredSize(new Dimension(50, 20));
		controls.add(slider1);
		slider1.addChangeListener(changeEvent -> {
			sensitivity = slider1.getValue() / 100.0;
			label1.setText("sensitivity=" + (int)(sensitivity*100)/100.0);
		});
		button = new Button("Corner Response");
		button.addActionListener(this);
		controls.add(button);
		JLabel label2 = new JLabel("threshold=" + threshold);
		controls.add(label2);
		JSlider slider2 = new JSlider(0, 100, threshold);
		slider2.setPreferredSize(new Dimension(50, 20));
		controls.add(slider2);
		slider2.addChangeListener(changeEvent -> {
			threshold = slider2.getValue();
			label2.setText("threshold=" + threshold);
		});
		button = new Button("Thresholding");
		button.addActionListener(this);
		controls.add(button);
		button = new Button("Non-max Suppression");
		button.addActionListener(this);
		controls.add(button);
		button = new Button("Display Corners");
		button.addActionListener(this);
		controls.add(button);
		// add two panels
		add("Center", main);
		add("South", controls);
		addWindowListener(new ExitListener());
		setSize(Math.max(width*2+100,850), height+110);
		setVisible(true);
	}
	class ExitListener extends WindowAdapter {
		public void windowClosing(WindowEvent e) {
			System.exit(0);
		}
	}
	// Action listener for button click events
	public void actionPerformed(ActionEvent e) {
		// generate Moravec corner detection result
		if ( ((Button)e.getSource()).getLabel().equals("Derivatives") )
			derivatives();
		else if( ((Button)e.getSource()).getLabel().equals("Corner Response") )
			cornerResponse();
		else if( ((Button)e.getSource()).getLabel().equals("Thresholding") )
			thresholding();
		else if( ((Button)e.getSource()).getLabel().equals("Non-max Suppression") )
			nonMaxSuppression();
		else if( ((Button)e.getSource()).getLabel().equals("Display Corners") )
			displayCorners();
	}

	// corner response
	public void cornerResponse(){

	}

	// Thresholding
	public void thresholding(){

	}

	// Non-max Suppression
	public void nonMaxSuppression(){

	}

	// Display corners
	public void displayCorners(){

	}

	public static void main(String[] args) {
		new CornerDetection(args.length==1 ? args[0] : "signal_hill.png");
	}

	// Helper method: add gaussian filter to image
	private BufferedImage gaussian(BufferedImage image) {
		BufferedImage result = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
		for(int r = 0; r < 3; r++)
			for (int i = 0; i < width; i++) {
				for (int j = 0; j < height; j++) {
					int [] mean = getMean(image, i, j);
					result.setRGB(i, j, new Color(mean[0], mean[1], mean[2]).getRGB());
				}
			}
		return result;
	}

	private int[] getMean(BufferedImage image, int i ,int j){
		int[] mean = new int[3];
		int r = 0;
		int g = 0;
		int b = 0;
		int count = 0;
		for (int k = -2; k <= 2; k++) {
			for (int k2 = -2; k2 <= 2; k2++) {
				int x = i + k;
				int y = j + k2;
				if (x < 0 || x >= width || y < 0 || y >= height) {
					int[] xy = getTheClosesForOBDPixles(x, y);
					x = xy[0];
					y = xy[1];
				}
				Color color = new Color(image.getRGB(x, y));
				r += color.getRed();
				g += color.getGreen();
				b += color.getBlue();
				count++;
			}
		}
		mean[0] = r/count;
		mean[1] = g/count;
		mean[2] = b/count;
		return mean;
	}

	private int[] getTheClosesForOBDPixles(int i, int j){
		int[] xy = new int[]{i,j};
		if(i < 0){
			xy[0] = 0;
		}else if(i >= width){
			xy[0] = width - 1;
		}
		if(j < 0){
			xy[1] = 0;
		}else if(j >= height){
			xy[1] = height - 1;
		}

		return xy;
	}

	// moravec implementation
	void derivatives() {
		BufferedImage guassianImage = gaussian(source.image);
		int l, t, r, b, dx, dy;
		Color clr1, clr2;
		int gray1, gray2;

		for ( int q=0 ; q<height ; q++ ) {
			t = q==0 ? q : q-1;
			b = q==height-1 ? q : q+1;
			for ( int p=0 ; p<width ; p++ ) {
				l = p==0 ? p : p-1;
				r = p==width-1 ? p : p+1;
				clr1 = new Color(guassianImage.getRGB(l,q));
				clr2 = new Color(guassianImage.getRGB(r,q));
				gray1 = clr1.getRed() + clr1.getGreen() + clr1.getBlue();
				gray2 = clr2.getRed() + clr2.getGreen() + clr2.getBlue();
				dx = (gray2 - gray1) / 3;
				clr1 = new Color(guassianImage.getRGB(p,t));
				clr2 = new Color(guassianImage.getRGB(p,b));
				gray1 = clr1.getRed() + clr1.getGreen() + clr1.getBlue();
				gray2 = clr2.getRed() + clr2.getGreen() + clr2.getBlue();
				dy = (gray2 - gray1) / 3;
				dx = Math.max(-128, Math.min(dx, 127));
				dy = Math.max(-128, Math.min(dy, 127));
				target.image.setRGB(p, q, new Color(dx+128, dy+128, 128).getRGB());
			}
		}
		target.repaint();
	}
}
