import javax.swing.JOptionPane;

/**
 * Starts DJ Set Planner.
 *
 * Responsibility: create the window and make sure no unexpected error closes the
 * program without telling the user.
 */
public class Main {

    /**
     * Program entry point.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        // Safety net (LO7): any error nobody expected is shown instead of silently ignored.
        Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                JOptionPane.showMessageDialog(null,
                        "Something unexpected went wrong:\n" + error
                        + "\nYour work in the window is still open. Try saving it.",
                        "Unexpected problem", JOptionPane.ERROR_MESSAGE));

        MainFrame frame = new MainFrame();
        frame.setVisible(true);
    }
}
