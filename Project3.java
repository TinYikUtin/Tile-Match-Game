import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

public class Project3 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainFrame::new);
    }
}

class MainFrame extends JFrame {
    //Declaring variables
    private int rows, columns, types;
    private char[][] grid;
    private final Color[] colors;
    private final Random random;
    private char currentTile;
    private final JButton[][] buttons;
    private JFrame colorFrame;

    public MainFrame() {
        initializeGridParameters();
        colors = chooseColors(types);
        random = new Random();
        currentTile = getRandomTile();

        //JFrame Setup
        setTitle("Tile Matching Game");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        //Main and Grid Panels. Buttons represents the Grid
        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel gridPanel = new JPanel(new GridLayout(rows, columns));
        buttons = new JButton[rows][columns];

        //Populate Grid with Buttons
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                JButton button = new JButton();
                button.addActionListener(new ButtonClickListener(j));
                buttons[i][j] = button;
                gridPanel.add(button);
            }
        }

        mainPanel.add(gridPanel, BorderLayout.CENTER); //Adds and position the grid to the center of layout
        add(mainPanel); //Adds the grid to the frame
        setLocationRelativeTo(null); //Sets position of the window to the center
        setVisible(true);
        showNextTileColor(currentTile);
    }

    //Initializing Grid by asking user input
    private void initializeGridParameters() {
        String input = JOptionPane.showInputDialog(null, "Enter the Number of Rows:");
        rows = Integer.parseInt(input);
        input = JOptionPane.showInputDialog(null, "Enter the Number of Columns:");
        columns = Integer.parseInt(input);
        input = JOptionPane.showInputDialog(null, "Enter the Number of Types:");
        types = Integer.parseInt(input);
        grid = new char[rows][columns];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                grid[i][j] = ' '; 
            }
        }
    }

    //Generate random colors and keep generating new ones if user clicks no
    private Color[] chooseColors(int numColors) {
        Random random = new Random();
        while (true) {
            Color[] colors = new Color[numColors];
            for (int i = 0; i < numColors; i++) {
                int red = random.nextInt(256);
                int green = random.nextInt(256);
                int blue = random.nextInt(256);
                colors[i] = new Color(red, green, blue);
            }
            int response = JOptionPane.showConfirmDialog(null, getColorPanel(colors), "Are these colors okay?", JOptionPane.YES_NO_OPTION);
            if (response == JOptionPane.YES_OPTION) {
                return colors;
            }
        }
    }

    //Show the next Tile's color in a seperate window. Once the user places a tile, the old window is automatically deleted and a new window pops up with the next color.
    private void showNextTileColor(char currentTile) {
        if (colorFrame != null) {
            colorFrame.dispose(); // Dispose the old color frame if it exists
        }
        
        colorFrame = new JFrame("Next Tile Color");
        colorFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel colorPanel = new JPanel();
        colorPanel.setBackground(colors[currentTile - 'A']);
        
        colorFrame.add(colorPanel);
        colorFrame.setSize(100, 100);
        colorFrame.setLocationRelativeTo(null);
        colorFrame.setVisible(true);
    }
        
    //Get the randomly generated Colors for the message box to display them
    private JPanel getColorPanel(Color[] colors) {
        JPanel panel = new JPanel(new GridLayout(1, colors.length));
        for (Color color : colors) {
            JPanel colorPanel = new JPanel();
            colorPanel.setBackground(color);
            panel.add(colorPanel);
        }
        return panel;
    }
    
    //Returns a random tile
    private char getRandomTile() {
        return (char) ('A' + random.nextInt(types));
    }

    //Class to handle button clicks by implementing ActionListener
    private class ButtonClickListener implements ActionListener {
        private final int column;

        public ButtonClickListener(int column) {
            this.column = column;
        }

        @Override
        public void actionPerformed(ActionEvent e) { //Calls methods when a button is pressed
            dropTile(column);
            updateGridButtons();
            showNextTileColor(currentTile); 
        }
    }
    //Places the tile and also check if a Column is full or not, then randomize the current tile to get the next tile
    private void dropTile(int column) {
        int row = rows - 1;
        while (grid[row][column] != ' ') {
            row--;
            if (row < 0) {
                JOptionPane.showMessageDialog(null, "A Column is Full...\nGAME OVER");
                System.exit(0);
            }
        }
        grid[row][column] = currentTile;   
        checkAndRemoveSets();
        currentTile = getRandomTile();
    }

    //Checks the entire Grid for Sets. If there is any, remove them. If not, slide down the tiles.
    private void checkAndRemoveSets() {
        boolean removed;
        do {
            removed = false;
            for (int i = rows - 1; i >= 0; i--) {
                for (int j = 0; j < columns; j++) {
                    if (grid[i][j] != ' ') {
                        if (checkForSet(i, j)) {
                            removed = true;
                            removeSet(i, j);
                        }
                    }
                }
            }
            slideTiles();
        } while (removed);
    }

    //Checks if there are Sets horizontally or vertically. 
    private boolean checkForSet(int i, int j) {
        char tile = grid[i][j];
        return (j + 2 < columns && grid[i][j + 1] == tile && grid[i][j + 2] == tile) ||
                (i + 2 < rows && grid[i + 1][j] == tile && grid[i + 2][j] == tile);
    }

    //Remove a Set and return a message to the user.
    private void removeSet(int i, int j) {
        char tile = grid[i][j];
        if (j + 2 < columns && grid[i][j + 1] == tile && grid[i][j + 2] == tile) {
            grid[i][j] = grid[i][j + 1] = grid[i][j + 2] = '*';
        }
        if (i + 2 < rows && grid[i + 1][j] == tile && grid[i + 2][j] == tile) {
            grid[i][j] = grid[i + 1][j] = grid[i + 2][j] = '*';
        }
        JOptionPane.showMessageDialog(null, "You made a Set! Click OK to Continue.", "Hurray!", JOptionPane.INFORMATION_MESSAGE);

    }

    //Slides down tiles
    private void slideTiles() {
        for (int j = 0; j < columns; j++) {
            for (int i = rows - 1; i >= 0; i--) {
                if (grid[i][j] == '*') {
                    for (int k = i; k > 0; k--) {
                        grid[k][j] = grid[k - 1][j];
                    }
                    grid[0][j] = ' ';
                }
            }
        }
    }
    
    //Update the color of the Tiles
    private void updateGridButtons() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if (grid[i][j] != ' ') {
                    buttons[i][j].setBackground(colors[grid[i][j] - 'A']);
                } else {
                    buttons[i][j].setBackground(null);
                }
            }
        }
    }
}
