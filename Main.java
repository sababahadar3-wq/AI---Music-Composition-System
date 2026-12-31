import javax.swing.*;


import javax.sound.midi.*;
import java.awt.*;

public class Main {

    static Sequencer sequencer;

    public static void main(String[] args) {

        JFrame frame = new JFrame("AI Music Composition System");
        frame.setSize(850, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(20, 35, 30));

        JLabel title = new JLabel(
            "AI MUSIC COMPOSITION SYSTEM",
            SwingConstants.CENTER
        );
        
        title.setForeground(new Color(100, 220, 160));
   title.setFont(new Font("Arial", Font.BOLD, 13));
title.setBorder(
    BorderFactory.createEmptyBorder(8, 10, 8, 10)
);

        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(Color.WHITE);

        JTextArea melodyArea = new JTextArea();
        melodyArea.setFont(new Font("Monospaced", Font.PLAIN, 18));
        melodyArea.setText("60 62 64 65 67 65 64 62");

        JScrollPane scrollPane = new JScrollPane(melodyArea);
        JTextArea generatedArea = new JTextArea();
generatedArea.setFont(
    new Font("Monospaced", Font.PLAIN, 18)
);
  melodyArea.setBackground(new Color(25, 40, 35));
melodyArea.setForeground(Color.WHITE);
melodyArea.setFont(new Font("Consolas", Font.PLAIN, 14));
melodyArea.setMargin(new Insets(10, 10, 10, 10));

generatedArea.setBackground(new Color(25, 40, 35));
generatedArea.setForeground(Color.WHITE);
generatedArea.setFont(new Font("Consolas", Font.PLAIN, 14));
generatedArea.setMargin(new Insets(10, 10, 10, 10));
generatedArea.setEditable(false);

JScrollPane generatedScrollPane =
    new JScrollPane(generatedArea);
    JPanel melodyPanel = new JPanel(new GridLayout(1, 2, 10, 10));

JPanel originalPanel = new JPanel(new BorderLayout());
originalPanel.add(new JLabel("ORIGINAL MELODY"), BorderLayout.NORTH);
originalPanel.add(scrollPane, BorderLayout.CENTER);

JPanel generatedPanel = new JPanel(new BorderLayout());
generatedPanel.add(new JLabel("GENERATED MELODY"), BorderLayout.NORTH);
generatedPanel.add(generatedScrollPane, BorderLayout.CENTER);

melodyPanel.add(originalPanel);
melodyPanel.add(generatedPanel);

        JButton generateButton = new JButton("Generate Melody");
        JButton playButton = new JButton("Play Music");
        JButton stopButton = new JButton("Stop Music");
        JButton pauseButton = new JButton("Pause Music");
        JButton resumeButton = new JButton("Resume Music");
        JButton analyzeButton = new JButton("AnalyzeButton");
        JButton transposeButton = new JButton("Transpose Melody");
      JButton minButton = new JButton("Find Minimum");
      JButton maxButton = new JButton("Find Maximum");
      JButton saveMidiButton = new JButton("Save MIDI");

        JLabel status = new JLabel(
            "Ready to compose music",
            SwingConstants.CENTER
        );
        status.setForeground(Color.WHITE);

        JComboBox<String> tempoBox = new JComboBox<>(
    new String[]{"Slow", "Normal", "Fast"}
);

tempoBox.setSelectedItem("Normal");
  tempoBox.setPreferredSize(new Dimension(70, 30));

   tempoBox.setBackground(new Color(35, 90, 65));
tempoBox.setForeground(Color.WHITE);
tempoBox.setFont(new Font("Arial", Font.BOLD, 13));
tempoBox.setFocusable(false);

        JPanel buttonPanel = new JPanel(new java.awt.GridLayout(1,1,1,1));
          buttonPanel.setBackground(new Color(20, 35, 30));
buttonPanel.setBorder(
    BorderFactory.createEmptyBorder(10, 10, 10, 10)
);
        buttonPanel.add(generateButton);
        buttonPanel.add(playButton);
         buttonPanel.add(stopButton);
         buttonPanel.add(pauseButton);
         buttonPanel.add(resumeButton);
         
        buttonPanel.add(analyzeButton);
        buttonPanel.add(transposeButton);
        buttonPanel.add(minButton);
        buttonPanel.add(maxButton);
        buttonPanel.add(saveMidiButton);
         JLabel tempoLabel = new JLabel("Tempo:");
tempoLabel.setForeground(Color.WHITE);
tempoLabel.setFont(new Font("Arial", Font.BOLD, 13));

buttonPanel.add(tempoLabel);
buttonPanel.add(tempoBox);

buttonPanel.add(tempoBox);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        bottomPanel.add(status, BorderLayout.SOUTH);

        // Generate sample melody

        generateButton.addActionListener(e -> {

    try {
        String input = melodyArea.getText().trim();

        if (input.isEmpty()) {
            throw new IllegalArgumentException();
        }

        String[] parts = input.split("\\s+");
        int[] notes = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {

            notes[i] = Integer.parseInt(parts[i]);

            if (notes[i] < 0 || notes[i] > 127) {
                throw new IllegalArgumentException();
            }
        }

        int[] generated = MusicComposer.generate(notes);

        StringBuilder result = new StringBuilder();

        for (int note : generated) {
            result.append(note).append(" ");
        }

        generatedArea.setText(result.toString().trim());

        status.setText("New melody generated successfully!");

    } catch (Exception ex) {

        JOptionPane.showMessageDialog(
            frame,
            "Please enter valid MIDI notes (0-127)."
        );
    }
});
        // Play music
        playButton.addActionListener(e -> {
            try {
                String input = generatedArea.getText().trim();

                if (input.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        frame, "Please enter melody notes!"
                    );
                    return;
                }

                String[] notes = input.split("\\s+");

                Sequence sequence = new Sequence(
                    Sequence.PPQ, 24
                );

                Track track = sequence.createTrack();

                // Piano instrument
                ShortMessage instrument = new ShortMessage();
                instrument.setMessage(
                    ShortMessage.PROGRAM_CHANGE, 0, 0, 0
                );
                track.add(new MidiEvent(instrument, 0));

                long tick = 0;

                for (String noteText : notes) {

                    int pitch = Integer.parseInt(noteText);

                    if (pitch < 0 || pitch > 127) {
                        throw new IllegalArgumentException(
                            "Notes must be between 0 and 127."
                        );
                    }

                    // Note ON
                    ShortMessage noteOn = new ShortMessage();
                    noteOn.setMessage(
                        ShortMessage.NOTE_ON, 0, pitch, 100
                    );
                    track.add(new MidiEvent(noteOn, tick));

                    // Note OFF
                    ShortMessage noteOff = new ShortMessage();
                    noteOff.setMessage(
                        ShortMessage.NOTE_OFF, 0, pitch, 0
                    );
                    track.add(new MidiEvent(noteOff, tick + 20));

                    tick += 24;
                }

                if (sequencer == null || !sequencer.isOpen()) {
                    sequencer = MidiSystem.getSequencer();

                    if (sequencer == null) {
                        throw new Exception(
                            "No MIDI playback device available."
                        );
                    }

                    sequencer.open();
                }

                if (sequencer.isRunning()) {
                    sequencer.stop();
                }

                sequencer.setSequence(sequence);
                 String selectedTempo = (String) tempoBox.getSelectedItem();

float tempoBpm = 120;

if ("Slow".equals(selectedTempo)) {
    tempoBpm = 60;
} 
else if ("Normal".equals(selectedTempo)) {
    tempoBpm = 120;
} 
else if ("Fast".equals(selectedTempo)) {
    tempoBpm = 180;
} 

sequencer.setTempoInBPM(tempoBpm);
                sequencer.setTickPosition(0);
                sequencer.start();

                status.setText("Playing your melody...");

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter numbers separated by spaces."
                );
            } catch (InvalidMidiDataException ex) {
                JOptionPane.showMessageDialog(
                    frame, "Invalid MIDI data."
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Music playback error: " + ex.getMessage()
                );
            }
        });
   boolean[] isPaused = {false};
        // Stop music
        stopButton.addActionListener(e -> {
            if (sequencer != null && sequencer.isOpen()) {
                sequencer.stop();
                sequencer.setTickPosition(0);
                isPaused[0] = false; 
            }

            status.setText("Music stopped.");
        });
          // Pause Music
pauseButton.addActionListener(e -> {
    if (sequencer != null && sequencer.isOpen()
            && sequencer.isRunning()) {

        sequencer.stop();
        isPaused[0] = true;
        status.setText("Music paused.");
    }
});

// Resume Music
resumeButton.addActionListener(e -> {
    if (sequencer != null && sequencer.isOpen()
            && isPaused[0]) {

        sequencer.start();
        isPaused[0] = false;
        status.setText("Music resumed.");
    }
});


        panel.add(title, BorderLayout.NORTH);
        panel.add(melodyPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        analyzeButton.addActionListener(e -> {
    try {
        String input = melodyArea.getText().trim();

        String[] parts = input.split("\\s+");
        int[] notes = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {
            notes[i] = Integer.parseInt(parts[i]);

            if (notes[i] < 0 || notes[i] > 127) {
                throw new IllegalArgumentException();
            }
        }

        String result = MotifAnalyzer.analyze(notes);

        JOptionPane.showMessageDialog(
            frame,
            result,
            "Motif Analysis",
            JOptionPane.INFORMATION_MESSAGE
        );

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
            frame,
            "Please enter valid notes (0-127)."
        );
    }
});

    
minButton.addActionListener(e -> {
    try {
        String[] parts = melodyArea.getText().trim().split("\\s+");
        int[] notes = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {
            notes[i] = Integer.parseInt(parts[i]);
        }

        SegmentTree st = new SegmentTree(notes);

        String l = JOptionPane.showInputDialog("Enter starting index:");
        if (l == null) return;

        String r = JOptionPane.showInputDialog("Enter ending index:");
        if (r == null) return;

        int left = Integer.parseInt(l);
        int right = Integer.parseInt(r);

        int result = st.getMin(left, right);

        JOptionPane.showMessageDialog(
            frame, "Minimum Pitch = " + result
        );

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
            frame, "Invalid input or range!"
        );
    }
});

  maxButton.addActionListener(e -> {
    try {
        String[] parts = melodyArea.getText().trim().split("\\s+");
        int[] notes = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {
            notes[i] = Integer.parseInt(parts[i]);
        }

        SegmentTree st = new SegmentTree(notes);

        String l = JOptionPane.showInputDialog("Enter starting index:");
        if (l == null) return;

        String r = JOptionPane.showInputDialog("Enter ending index:");
        if (r == null) return;

        int left = Integer.parseInt(l);
        int right = Integer.parseInt(r);


        int result = st.getMax(left, right);
        if (left < 0 || right >= notes.length || left > right) {
    throw new IllegalArgumentException();
}

int maximum = st.queryMax(1, 0, notes.length - 1, left, right);

JOptionPane.showMessageDialog(
    frame,
    "Maximum pitch: " + maximum
);

        JOptionPane.showMessageDialog(
            frame, "Maximum Pitch = " + result
        );

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
            frame, "Invalid input or range!"
        );
    }
});
  transposeButton.addActionListener(e -> {
    try {
        String[] parts = melodyArea.getText().trim().split("\\s+");
        int[] notes = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {
            notes[i] = Integer.parseInt(parts[i]);

            if (notes[i] < 0 || notes[i] > 127) {
                throw new IllegalArgumentException();
            }
        }

        SegmentTree st = new SegmentTree(notes);

        String l = JOptionPane.showInputDialog("Enter starting index:");
        if (l == null) return;

        String r = JOptionPane.showInputDialog("Enter ending index:");
        if (r == null) return;

        String v = JOptionPane.showInputDialog(
            "Enter pitch change (e.g. 2 or -2):"
        );
        if (v == null) return;

        int left = Integer.parseInt(l);
        int right = Integer.parseInt(r);
        int shift = Integer.parseInt(v);

        int minimum = st.getMin(left, right);
        int maximum = st.getMax(left, right);

        if (minimum + shift < 0 || maximum + shift > 127) {
            JOptionPane.showMessageDialog(
                frame, "Pitch must remain between 0 and 127!"
            );
            return;
        }

        st.transpose(left, right, shift);

        StringBuilder updated = new StringBuilder();

        for (int i = 0; i < notes.length; i++) {
            updated.append(st.getMin(i, i)).append(" ");
        }

        melodyArea.setText(updated.toString().trim());

        JOptionPane.showMessageDialog(
            frame, "Melody transposed successfully!"
        );

    } catch (Exception ex) {
        JOptionPane.showMessageDialog(
            frame, "Invalid input or range!"
        );
    }
});
saveMidiButton.addActionListener(e -> {

    try {
        String input = generatedArea.getText().trim();

        if (input.isEmpty()) {
            throw new IllegalArgumentException();
        }

        String[] parts = input.split("\\s+");
        int[] notes = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {
            notes[i] = Integer.parseInt(parts[i]);

            if (notes[i] < 0 || notes[i] > 127) {
                throw new IllegalArgumentException();
            }
        }

        Sequence sequence =
            new Sequence(Sequence.PPQ, 24);

        Track track = sequence.createTrack();

        ShortMessage instrument = new ShortMessage();
        instrument.setMessage(
            ShortMessage.PROGRAM_CHANGE, 0, 0, 0
        );

        track.add(new MidiEvent(instrument, 0));

        long tick = 0;

        for (int note : notes) {

            ShortMessage on = new ShortMessage();
            on.setMessage(
                ShortMessage.NOTE_ON, 0, note, 100
            );

            track.add(new MidiEvent(on, tick));

            ShortMessage off = new ShortMessage();
            off.setMessage(
                ShortMessage.NOTE_OFF, 0, note, 0
            );

            track.add(new MidiEvent(off, tick + 20));

            tick += 24;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
            new java.io.File("MyComposition.mid")
        );

        int choice = chooser.showSaveDialog(frame);

        if (choice == JFileChooser.APPROVE_OPTION) {

            java.io.File file = chooser.getSelectedFile();

            if (!file.getName().toLowerCase().endsWith(".mid")) {
                file = new java.io.File(
                    file.getAbsolutePath() + ".mid"
                );
            }

            int result = MidiSystem.write(
                sequence, 1, file
            );

            if (result == -1) {
                throw new Exception("MIDI format not supported.");
            }

            JOptionPane.showMessageDialog(
                frame,
                "MIDI file saved successfully!"
            );
        }

    } catch (Exception ex) {

        JOptionPane.showMessageDialog(
            frame,
            "Unable to save MIDI: " + ex.getMessage()
        );
    }
});

 Color buttonColor = new Color(35, 90, 65);
Color textColor = Color.WHITE;

JButton[] buttons = {
    generateButton,
    playButton,
    stopButton,
    pauseButton,
    resumeButton,
    analyzeButton,
    transposeButton,
    minButton,
    maxButton,
    saveMidiButton
};

for (JButton btn : buttons) {
    btn.setBackground(buttonColor);
    btn.setForeground(textColor);
    btn.setFocusPainted(false);
    btn.setFont(new Font("Arial", Font.BOLD, 12));
    btn.setPreferredSize(new Dimension(115, 35));
}
        frame.add(panel);
        frame.setVisible(true);
    }
}