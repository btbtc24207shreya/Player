//javac -cp "library/*" Player.java
//java -cp ".;library/*" Player

import uk.co.caprica.vlcj.player.base.MediaPlayer;
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter;
import uk.co.caprica.vlcj.player.component.EmbeddedMediaPlayerComponent;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.io.File;
import java.util.ArrayList;

class Player implements ActionListener{
	JFrame frame;
	JPanel jpButtons;

    	JSlider jsSeek;
	JLabel jlabTime;

   	JSlider jsVolume;
	JLabel jlabVolume;

    	DefaultListModel<String> listModel;
    	JList<String> jlist;
    	ArrayList<File> files;

    	EmbeddedMediaPlayerComponent video;
    	MediaPlayer player;

    	int current;      //index of currently playing video
    	boolean fullScreen;

	Player(){
		frame = new JFrame("Video Player");
		frame.setSize(900,500);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		video = new EmbeddedMediaPlayerComponent();
        	player = video.mediaPlayer();
		
		current = -1;
        	fullScreen = false;
        
	        makePlaylist();
  		makeButtons();
        	makeSliders();
                makeTimer();
               	makePlayerListener();
        
        	JPanel jpSeek = new JPanel(new BorderLayout()); //panel for seek slider
        	jpSeek.add(jsSeek, BorderLayout.CENTER); //slider in center
		jpSeek.add(jlabTime, BorderLayout.EAST); //timer in east

		JPanel jpBottom = new JPanel(new GridLayout(2, 1)); //nesting seek panel over buttons panel
		jpBottom.add(jpSeek); //seek goes on top
		jpBottom.add(jpButtons); //buttons below seek
        
        	frame.add(video, BorderLayout.CENTER);
        	frame.add(jlist, BorderLayout.EAST);
        	frame.add(jpBottom, BorderLayout.SOUTH);
        
        	frame.setVisible(true);
    	}
	
	public void actionPerformed(ActionEvent ae){
		String actionCommand = ae.getActionCommand();

		if(actionCommand.equals("Open")){
			openVideo();	
		}
		else if(actionCommand.equals("Previous")){
            		playVideo(current - 1);
        	} 
		else if(actionCommand.equals("Play/Pause")){
            		playPause();
        	} 
		else if(actionCommand.equals("Stop")){
            		player.controls().stop();
    			jsSeek.setValue(0); //move slider back to start
    			jlabTime.setText("00:00 / 00:00"); //reset timer
        	} 
		else if(actionCommand.equals("Next")){
            		playVideo(current + 1);
        	} 
		else if(actionCommand.equals("Full Screen")){
            		toggleFullScreen();
        	}
	}


	void makePlaylist(){
		files = new ArrayList<File>(); //actual files with location
		listModel = new DefaultListModel<String>(); //names to display
		jlist = new JList<String>(listModel); //jList creates with listModel passed

        	//play a video when it is double-clicked.
		jlist.addMouseListener(new MouseListener(){
			public void mouseClicked(MouseEvent me){
				if(me.getClickCount() == 2)
					playVideo(jlist.getSelectedIndex());
			}
			public void mousePressed(MouseEvent me){}
			public void mouseReleased(MouseEvent me){}
			public void mouseEntered(MouseEvent me){}
			public void mouseExited(MouseEvent me){}
		});
	}
	
	void makeButtons(){
        	JButton open = new JButton("Open");
        	JButton previous = new JButton("Previous");
        	JButton play = new JButton("Play/Pause");
        	JButton stop = new JButton("Stop");
        	JButton next = new JButton("Next");
        	JButton full = new JButton("Full Screen");
        
        	jpButtons = new JPanel(); //add the buttons to panel
        	jpButtons.add(open);
        	jpButtons.add(previous);
        	jpButtons.add(play);
        	jpButtons.add(stop);
        	jpButtons.add(next);
        	jpButtons.add(full);
        
        	open.addActionListener(this);
        	previous.addActionListener(this);
        	play.addActionListener(this);
        	stop.addActionListener(this);
        	next.addActionListener(this);
        	full.addActionListener(this);
    	}
	
	String formatTime(long ms) {
    		long totalSeconds = ms / 1000;
    		long h = totalSeconds / 3600;
    		long m = (totalSeconds % 3600) / 60;
    		long s = totalSeconds % 60;
    		if (h > 0)
        		return String.format("%d:%02d:%02d", h, m, s); //padded 0s for m and s
    		return String.format("%02d:%02d", m, s);
	}	

	void makeSliders(){
		//seek slider, also shows progress
        	jsSeek = new JSlider(0, 100, 0);
        	jsSeek.addChangeListener(new ChangeListener(){
            		public void stateChanged(ChangeEvent ce){
                		if (jsSeek.getValueIsAdjusting()){
                   	 		player.controls().setPosition(jsSeek.getValue() / 100f);  //argument can only be 0-1
					long length = player.status().length(); //total duration
            				if (length > 0)
                				jlabTime.setText(formatTime(length * jsSeek.getValue() / 100) + " / " + formatTime(length));
				}
            		}
        	});
        
		//volume slider
        	jsVolume = new JSlider(0, 100, 80);
        	jsVolume.addChangeListener(new ChangeListener(){
            		public void stateChanged(ChangeEvent ce){
                		player.audio().setVolume(jsVolume.getValue());
				jlabVolume.setText(jsVolume.getValue() + "%");
            		}
        	});

        	jpButtons.add(new JLabel("Volume"));
        	jpButtons.add(jsVolume);

		jlabVolume = new JLabel(jsVolume.getValue() + "%");
		jpButtons.add(jlabVolume);
		jlabTime = new JLabel("00:00 / 00:00");
	}



	void makeTimer(){
    		Timer timer = new Timer(500, new ActionListener(){     //timer calls actionPerformed every 500ms
        		public void actionPerformed(ActionEvent ae){
            			long length = player.status().length();  //total duration
            			long time = player.status().time(); //current position

            			if(player.status().isPlaying() && length > 0){
               	 			player.audio().setVolume(jsVolume.getValue());

                			if (!jsSeek.getValueIsAdjusting()){ //when not dragging seek slider
                    				jsSeek.setValue((int)(time * 100 /length)); //convert to percentage
                    				jlabTime.setText(formatTime(time) + " / " + formatTime(length));
                			}
            			}
        		}
    		});
    		timer.start();
	}

    
    	void makePlayerListener(){ //detecting end of video
        	player.events().addMediaPlayerEventListener(new MediaPlayerEventAdapter(){ //MediaPlayerEventAdapter() so that we don't have to override each method in MediaPlayerEventListener interface
            		public void finished(MediaPlayer mp){   // overriding finished, called automatically by vlc media
                		SwingUtilities.invokeLater(new Runnable(){
                    			public void run(){
                        			if (current + 1 < files.size()) //if there is another video after current one 
                            				playVideo(current + 1);
                       				else
                            				player.controls().stop(); //current one was the last so stop
                    			}
                		});
            		}
        	});
    	}

    // Choose a video and add it to the playlist.
    	void openVideo(){
        	JFileChooser jfc = new JFileChooser();
        	if(jfc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION){  //user pressed open
            		File file = jfc.getSelectedFile();
            		files.add(file);
            		listModel.addElement(file.getName());
            		playVideo(files.size() - 1);
        	}
    	}

    
    	void playVideo(int index){   //play the video at the given position in the playlist.
        	if(index>= 0 && index< files.size()){
            		current = index;
            		jlist.setSelectedIndex(index); //highlight the currently playing video in the playlist
            		jsSeek.setValue(0); //put seek to start
           		player.media().play(files.get(index).getAbsolutePath()); //telling vlc to load file and start playing it
        	}
    	}

   
    	void playPause(){
        	if(player.status().isPlaying())
            		player.controls().pause(); //if playing -> then pause
        	else
            		player.controls().play(); //if paused -> then play
    	}

    
    	void toggleFullScreen(){
        	fullScreen= !fullScreen;
        	jlist.setVisible(!fullScreen); //hide playlist in full screen, visible when not full screen
        	GraphicsDevice screen = frame.getGraphicsConfiguration().getDevice(); //finds which monitor the window is on. 
        	if(fullScreen)
            		screen.setFullScreenWindow(frame);
        	else
            		screen.setFullScreenWindow(null);
    	}

    	public static void main(String[] args){
        	SwingUtilities.invokeLater(new Runnable(){
            		public void run(){
                		new Player();
            		}
        	});
    	}

}
















