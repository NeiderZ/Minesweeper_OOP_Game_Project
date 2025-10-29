/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package minesweeper;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.JOptionPane;
import javax.swing.ImageIcon;

/**
 *
 * @author NeiderZ
 */
public class Minesweeper{
    
    int tileSize = 70;
    int numRows = 8, numCols = 8;
    int frameWidth = numRows * tileSize;
    int frameHeight = numCols * tileSize;
    
    JFrame frame = new JFrame("Minesweeper");
    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JPanel gameFrame = new JPanel();
    JLabel timeLabel = new JLabel();
    int time = 0;

    boolean start = false;
    JButton startButton = new JButton("Start");
    
    ImageIcon image = new ImageIcon(getClass().getResource("boom.png"));
    
    Timer timer;
    
    int mineCount = 10;
    Tiles[][] tiles = new Tiles[numRows][numCols];
    ArrayList<Tiles> mines;
    Random random = new Random();
    
    int saveTilesFound = 0;
    boolean gameOver = false;
    int level = 1;
    
    class Tiles extends JButton{
        
        int row, col;
        
        Tiles(int row, int col){
            this.row = row;
            this.col = col;
        }
    }
    
    Minesweeper(){
        frame.setSize(frameWidth, frameHeight);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.setResizable(false);
        
        textLabel.setFont(new Font("TimesRoman", Font.PLAIN, 25));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textLabel.setText("Minesweeper (LEVEL 1)");
        
        timeLabel.setFont(new Font("TimesRoman", Font.PLAIN, 25));
        timeLabel.setHorizontalAlignment(JLabel.RIGHT);
        timeLabel.setText("Time : 0s");
        
        textPanel.setLayout(new BorderLayout());
        textPanel.add(textLabel, BorderLayout.CENTER);
        textPanel.add(timeLabel, BorderLayout.EAST);
        textPanel.add(startButton, BorderLayout.WEST);
        startButton.addActionListener(e -> start_game());
        
        frame.add(textPanel, BorderLayout.NORTH);
        
        gameFrame.setLayout(new GridLayout(numRows, numCols));
        frame.add(gameFrame);

        timer = new Timer(1000, e-> {
            if(!gameOver && start){
                time++;
                if(time > 10 && time < 13) textLabel.setText("Faster bro! You can do it!");
                else if(time > 20 && time < 23) textLabel.setText("This is so easy bro!");
                else if(time > 30 && time < 33) textLabel.setText("You take so long man");
                else if(time > 40 && time < 43) textLabel.setText("This is not for you man");
                else if(time > 50 && time < 53) textLabel.setText("Go play valorant");
                timeLabel.setText("Time : " + time + "s");
            }
        });
        timer.start();
        
        for(int row = 0;row < numRows;row++){
            for(int col = 0;col < numCols;col++){
                Tiles tile = new Tiles(row, col);
                tiles[row][col] = tile;
                
                tile.setMargin(new Insets(0, 0, 0, 0));
                tile.setFont(new Font("Arial Unicode MS", Font.PLAIN, 25));
                tile.setEnabled(false);
                
                tile.addMouseListener(new MouseAdapter(){
                    @Override
                    public void mousePressed(MouseEvent e){
                        
                        if(gameOver){
                            return;
                        }
                        
                        Tiles tile = (Tiles) e.getSource();
                        
                        if(e.getButton()== MouseEvent.BUTTON1){
                            if(tile.getText() == ""){
                                if(mines.contains(tile)){
                                    revealMines();
                                }
                                else{
                                    checkMines(tile.row, tile.col);
                                }
                            }
                        }
                        else if(e.getButton() == MouseEvent.BUTTON3){
                            if(tile.getText() == "" && tile.isEnabled()){
                                tile.setText("🚩");
                            }
                            else if(tile.getText() == "🚩"){
                                tile.setText("");
                            }
                        }
                    }
                });
                
                gameFrame.add(tile);
            }
        }
        
        frame.setVisible(true);
    }
    
    void revealMines(){
        for(int i = 0;i < mines.size();i++){
            Tiles tile = mines.get(i);
            tile.setText("💣");
        }
        
        gameOver = true;
        textLabel.setText("GAME OVER!");
        JOptionPane.showMessageDialog(frame, "", "KA BOOM! YOU ARE NOOB!", JOptionPane.INFORMATION_MESSAGE, image);
    }
    
    void checkMines(int row, int col){
        if(row < 0 || row >= numRows || col < 0 || col >= numCols){
            return;
        } 
        
        Tiles tile = tiles[row][col];
        if(!tile.isEnabled()){
            return;
        }
        tile.setEnabled(false);
        
        saveTilesFound++;
        
        int minesFound = 0;
        
        minesFound = minesFound + countMine(row - 1, col - 1);
        minesFound = minesFound + countMine(row - 1, col);
        minesFound = minesFound + countMine(row - 1, col + 1);
        minesFound = minesFound + countMine(row, col - 1);
        minesFound = minesFound + countMine(row, col + 1);
        minesFound = minesFound + countMine(row + 1, col - 1);
        minesFound = minesFound + countMine(row + 1, col);
        minesFound = minesFound + countMine(row + 1, col + 1);
        
        if(minesFound > 0){
            tile.setText(Integer.toString(minesFound));
        }
        else{
            tile.setText("");
            
            checkMines(row - 1, col - 1);
            checkMines(row - 1, col);
            checkMines(row - 1, col + 1);
            checkMines(row, col - 1);
            checkMines(row, col + 1);
            checkMines(row + 1, col - 1);
            checkMines(row + 1, col);
            checkMines(row + 1, col + 1);
        }
        
        if(saveTilesFound == numRows * numCols - mines.size()){
            gameOver = true;
            textLabel.setText("YOU ESCAPED LEVEL " + level + "!");
            if(time < 10) JOptionPane.showMessageDialog(frame, "ARE YOU THE FLASH?!\ngo to the next level");
            else JOptionPane.showMessageDialog(frame, "You are like a turtle\ngo to the next level");

            nextLevel();
        }
    }
    
    int countMine(int row, int col){
        if(row < 0 || row >= numRows || col < 0 || col >= numCols){
            return 0;
        } 
        if(mines.contains(tiles[row][col])){
            return 1;
        }
        return 0;
    }
    
    void start_game(){
        if(!start){
            start = true;
            textLabel.setText("Game Started!");
            startButton.setText("Restart");

            for(int i = 0;i < numRows;i++){
                for(int j = 0;j < numCols;j++){
                    tiles[i][j].setEnabled(true);
                }
            }

            setMines();
        }
        else{ 
            restart();
        }
    }
    
    void restart(){
        level = 1;
        setLevel(level);
        reGame();
    }
    
    void nextLevel(){
        level++;
        
        if(level > 3){
            gameOver = true;
            textLabel.setText("YOU DID IT!");
            JOptionPane.showMessageDialog(frame, "🎉 Congratulations! You escaped from bomb field! 🎉");
            
            restart();
        }
        else{
            setLevel(level);
            reGame();
        }
    }
    
    void setLevel(int level){
        switch(level){
            case 1 :
                numRows = 8;
                numCols = 8;
                mineCount = 10;
                break;
            case 2 :
                numRows = 9;
                numCols = 9;
                mineCount = 20;
                break;
            case 3 :
                numRows = 10;
                numCols = 10;
                mineCount = 35;
                break;
        }
        frameWidth = numCols * tileSize;
        frameHeight = numRows * tileSize;
    }
    
    void reGame(){
        start = false;
        gameOver = false;
        saveTilesFound = 0;
        time = 0;
        timeLabel.setText("Time : 0s");
        textLabel.setText("Minesweeper (LEVEL " + level + ")");

        gameFrame.removeAll();
        tiles = new Tiles[numRows][numCols];

        gameFrame.setLayout(new GridLayout(numRows, numCols));
        for(int i=0; i<numRows; i++){
            for(int j=0; j<numCols; j++){
                Tiles tile = new Tiles(i, j);
                tiles[i][j] = tile;

                tile.setMargin(new Insets(0,0,0,0));
                tile.setFont(new Font("Arial Unicode MS", Font.PLAIN, 25));
                tile.setEnabled(true);

                tile.addMouseListener(new MouseAdapter(){
                    @Override
                    public void mousePressed(MouseEvent e){
                        if(gameOver) return;
                        Tiles t = (Tiles) e.getSource();
                        if(e.getButton() == MouseEvent.BUTTON1){
                            if(t.getText().equals("")){
                                if(mines.contains(t)) revealMines();
                                else checkMines(t.row, t.col);
                            }
                        } else if(e.getButton() == MouseEvent.BUTTON3){
                            if(t.getText().equals("") && t.isEnabled()) t.setText("🚩");
                            else if(t.getText().equals("🚩")) t.setText("");
                        }
                    }
                });

                gameFrame.add(tile);
            }
        }

        gameFrame.revalidate();
        gameFrame.repaint();

        setMines();
        start = true;
    }
    
    void setMines(){
        mines = new ArrayList<Tiles>();
        
       int mineLeft = mineCount;
        while(mineLeft > 0){
            int r = random.nextInt(numRows);
            int c = random.nextInt(numCols);
            
            Tiles tile = tiles[r][c];
            if(!mines.contains(tile)){
                mines.add(tile);
                mineLeft -= 1;
            }
        }
    }
    
    public static void main(String[] args){
        Minesweeper minesweeper = new Minesweeper();
    }
}