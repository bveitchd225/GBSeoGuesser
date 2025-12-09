import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class GBSeoGuesser extends JPanel implements ActionListener {

    private JButton submit;
    private JButton switchFloors;
    private JButton switchMode;
    private JButton nextProblem;

    private Image bigFirstFloor;
    private Image bigSecondFloor;
    private Image miniFirstFloor;
    private Image miniSecondFloor;

    private ArrayList<Image> problems;
    private ArrayList<Image> miniProblems;

    private int[][] targets = {
            { 650, 416, 1 },
            {577, 175, 1},
            {726, 181, 1}
    };
    private int currentProblem = 0;
    // private int targetX = 650;
    // private int targetY = 416;

    private boolean submitted;
    private int markerX = -50;
    private int markerY = -50;
    private int markerFloor = -1;
    private double distanceToTarget = -1;
    private double pointsToGain = -1;

    private int score = 0;

    private String viewMode;
    private int currentFloor = 1;

    public GBSeoGuesser() {
        setLayout(null);
        problems = new ArrayList<>();
        miniProblems = new ArrayList<>();

        try {
            bigFirstFloor = ImageIO.read(new File("maps/first.png"));
            miniFirstFloor = bigFirstFloor.getScaledInstance(195, 150, Image.SCALE_DEFAULT);
            bigFirstFloor = bigFirstFloor.getScaledInstance(780, 600, Image.SCALE_DEFAULT);
            bigSecondFloor = ImageIO.read(new File("maps/second.png"));
            miniSecondFloor = bigSecondFloor.getScaledInstance(195, 150, Image.SCALE_DEFAULT);
            bigSecondFloor = bigSecondFloor.getScaledInstance(780, 600, Image.SCALE_DEFAULT);
            problems.add(ImageIO.read(new File("locations/pic0.jpg")).getScaledInstance(780, 600, Image.SCALE_SMOOTH));
            miniProblems.add(ImageIO.read(new File("locations/pic0.jpg")).getScaledInstance(195, 150, Image.SCALE_SMOOTH));
            problems.add(ImageIO.read(new File("locations/pic1.jpg")).getScaledInstance(780, 600, Image.SCALE_SMOOTH));
            miniProblems.add(ImageIO.read(new File("locations/pic1.jpg")).getScaledInstance(195, 150, Image.SCALE_SMOOTH));
            problems.add(ImageIO.read(new File("locations/pic2.jpg")).getScaledInstance(780, 600, Image.SCALE_SMOOTH));
            miniProblems.add(ImageIO.read(new File("locations/pic2.jpg")).getScaledInstance(195, 150, Image.SCALE_SMOOTH));

        } catch (IOException e) {
            e.printStackTrace();
        }

        submit = new JButton("Submit");
        submit.setBounds(10, 10, 80, 40);
        submit.addActionListener(this);
        this.add(submit);
        submit.setEnabled(false);

        switchFloors = new JButton("Switch Floor");
        switchFloors.setBounds(1057, 720 / 2 - 40 / 2, 195, 40);
        switchFloors.addActionListener(this);
        this.add(switchFloors);
        switchFloors.setVisible(false);

        switchMode = new JButton("Switch to Map");
        switchMode.setBounds(1280/2 - 140/2, 10, 140, 40);
        switchMode.addActionListener(this);
        this.add(switchMode);

        nextProblem = new JButton("Next Problem");
        nextProblem.setBounds(1280-10-140, 10, 140, 40);
        nextProblem.addActionListener(this);
        this.add(nextProblem);
        nextProblem.setEnabled(false);

        viewMode = "problem";
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        switchFloors.setVisible(false);

        if (viewMode.equals("problem")) {
            g.drawImage(problems.get(currentProblem), 1280 / 2 - 780 / 2, 720 / 2 - 600 / 2, this);
            g.drawImage(miniFirstFloor, 1280 / 2 + 780 / 2 + 27, 720 / 2 - 27 - 150, this);
            g.drawImage(miniSecondFloor, 1280 / 2 + 780 / 2 + 27, 720 / 2 + 27, this);

        } 
        else if (viewMode.equals("map")) {
            switchFloors.setVisible(true);
            if (currentFloor == 1) {
                g.drawImage(bigFirstFloor, 1280 / 2 - 780 / 2, 720 / 2 - 600 / 2, this);
            } else if (currentFloor == 2) {
                g.drawImage(bigSecondFloor, 1280 / 2 - 780 / 2, 720 / 2 - 600 / 2, this);
            } else {

            }
            g.drawImage(miniProblems.get(currentProblem), 27, 720 / 2 - 150 / 2, this);
            g.drawString("Click on the map where the camera was when the picture was taken", 440, 700);
        } 
        else {
            System.out.println(viewMode + " not recognized.");
        }

        // Draw marker
        if (viewMode.equals("map") && currentFloor == markerFloor) {
            g.setColor(Color.RED);
            g.fillOval(markerX - 3, markerY - 3, 6, 6);
        }

        if (distanceToTarget != -1 && submitted) {
            g.drawLine(markerX, markerY, targets[currentProblem][0], targets[currentProblem][1]);
            g.fillOval(targets[currentProblem][0] - 3, targets[currentProblem][1] - 3, 6, 6);
            g.setColor(Color.BLACK);
            g.drawString("Distance: " + (int) distanceToTarget + " ft.", 20, 680);
            g.drawString("Points gained: +" + (int) pointsToGain, 20, 695);
        } 
        g.drawString("Score: " + score, 20, 710);

    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == submit) {
            if (distanceToTarget != -1) {
                submitted = true;
                nextProblem.setEnabled(true);
                submit.setEnabled(false);
                score += pointsToGain;
            }
        }
        if (ae.getSource() == switchFloors) {
            if (currentFloor == 1) {
                currentFloor = 2;
            } else if (currentFloor == 2) {
                currentFloor = 1;
            }
        }
        if (ae.getSource() == switchMode) {
            if (viewMode.equals("problem")) {
                viewMode = "map";
                switchMode.setText("Switch to Problem");
            } else if (viewMode.equals("map")) {
                viewMode = "problem";
                switchMode.setText("Switch to Map");
            }
        }
        if (ae.getSource() == nextProblem) {
            submitted = false;
            markerX = -50;
            markerY = -50;
            markerFloor = -1;
            distanceToTarget = -1;
            pointsToGain = -1;
            viewMode = "problem";
            switchMode.setText("Switch to Map");
            currentProblem++;
            currentProblem = currentProblem%problems.size();
        }
        repaint();
    }

    public void onMouseClick(MouseEvent event) {
        if (viewMode.equals("map")) {
            if (!submitted) {
                submit.setEnabled(true);
                markerX = event.getX() - 8;
                markerY = event.getY() - 31;
                markerFloor = currentFloor;
                distanceToTarget = Math.sqrt(Math.pow(targets[currentProblem][0] - markerX, 2)
                + Math.pow(targets[currentProblem][1] - markerY, 2));
                double diag = Math.sqrt(Math.pow(780,2) + Math.pow(600,2));
                pointsToGain = 5000 * Math.pow(Math.E, -10 * distanceToTarget / diag);
            }
        }
        System.out.println(markerX + ", " + markerY);
        repaint();
    }

    public static void main(String[] args) {
        JFrame f = new JFrame();
        GBSeoGuesser game = new GBSeoGuesser();
        game.setPreferredSize(new Dimension(1280, 720));
        f.add(game);
        f.pack();
        f.addMouseListener(new MouseListener() {

            @Override
            public void mouseClicked(MouseEvent e) {
                game.onMouseClick(e);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                // TODO Auto-generated method stub

            }

            @Override
            public void mouseReleased(MouseEvent e) {
                // TODO Auto-generated method stub

            }

            @Override
            public void mouseEntered(MouseEvent e) {
                // TODO Auto-generated method stub

            }

            @Override
            public void mouseExited(MouseEvent e) {
                // TODO Auto-generated method stub

            }

        });
        f.setVisible(true);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

}