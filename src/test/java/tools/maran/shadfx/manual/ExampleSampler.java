package tools.maran.shadfx.manual;

import static tools.maran.shadfx.manual.Samples.bold;
import static tools.maran.shadfx.manual.Samples.defaultButton;
import static tools.maran.shadfx.manual.Samples.group;
import static tools.maran.shadfx.manual.Samples.muted;
import static tools.maran.shadfx.manual.Samples.page;
import static tools.maran.shadfx.manual.Samples.styled;

import javafx.collections.FXCollections;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import tools.maran.shadfx.Styles;

/// Shows common application screens built from the controls, cards, variants and utility classes, to see the colors
/// and the spacing presets in context.
///
/// @author Marius Hanl
final class ExampleSampler {

    private ExampleSampler() {
    }

    static ScrollPane view() {
        FlowPane cards = styled(new FlowPane(signIn(), profile(), stats(), dangerZone()), Styles.GAP_4);
        return page(cards, inbox());
    }

    private static Node signIn() {
        Button signIn = defaultButton("Sign in");
        Button sso = new Button("Continue with SSO");
        for (Button button : new Button[] { signIn, sso }) {
            button.setMaxWidth(Double.MAX_VALUE);
        }

        // The link beside the label, like the login of shadcn/ui
        HBox passwordLabel = new HBox(new Label("Password"), grow(), new Hyperlink("Forgot password?"));
        passwordLabel.setAlignment(Pos.CENTER_LEFT);
        VBox password = styled(new VBox(passwordLabel, new PasswordField()), Styles.GAP_1);

        return card(header("Sign in", "Enter your email below to sign in to your account"),
                field("Email", new TextField()), password, new CheckBox("Remember me"), signIn, sso);
    }

    private static Node profile() {
        GridPane form = styled(new GridPane(), Styles.GAP_2);
        form.addRow(0, new Label("Name"), new TextField("Jane Doe"));
        form.addRow(1, new Label("Email"), new TextField("jane@example.com"));
        ChoiceBox<String> language = new ChoiceBox<>(
                FXCollections.observableArrayList("English", "Deutsch", "Français"));
        language.setValue("English");
        form.addRow(2, new Label("Language"), language);
        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(Region.USE_PREF_SIZE);
        form.getColumnConstraints().add(labels);

        RadioButton[] themes = { new RadioButton("System"), new RadioButton("Light"), new RadioButton("Dark") };
        group(0, themes);

        CheckBox updates = new CheckBox("Product updates");
        updates.setSelected(true);
        VBox notifications = styled(new VBox(bold("Notifications"), updates, new CheckBox("Security alerts"),
                new CheckBox("Newsletter")), Styles.GAP_2);

        ButtonBar buttons = new ButtonBar();
        Button cancel = new Button("Cancel");
        cancel.setCancelButton(true);
        ButtonBar.setButtonData(cancel, ButtonBar.ButtonData.CANCEL_CLOSE);
        Button save = defaultButton("Save");
        ButtonBar.setButtonData(save, ButtonBar.ButtonData.OK_DONE);
        buttons.getButtons().addAll(cancel, save);

        VBox theme = styled(new VBox(bold("Theme"), styled(new HBox(themes), Styles.GAP_3)), Styles.GAP_2);
        return card(header("Profile", "Manage your account settings"), form, new Separator(), theme, notifications,
                buttons);
    }

    private static Node stats() {
        ProgressBar goal = new ProgressBar(0.72);
        goal.setMaxWidth(Double.MAX_VALUE);
        return card(stat("Total revenue", "$45,231.89", "+20.1% from last month"),
                new Separator(), stat("Subscriptions", "+2,350", "+180.1% from last month"),
                new Separator(), styled(new VBox(muted("Monthly goal"), goal, muted("72% reached")), Styles.GAP_1));
    }

    private static Node dangerZone() {
        Button delete = styled(new Button("Delete account"), Styles.DESTRUCTIVE);
        return card(header("Danger zone", "This permanently deletes your account and all of its data."), delete);
    }

    private static Node inbox() {
        ToggleButton[] filter = { styled(new ToggleButton("All mail"), Styles.GHOST),
                styled(new ToggleButton("Unread"), Styles.GHOST) };
        group(0, filter);
        TextField search = new TextField();
        search.setPromptText("Search");
        ToolBar toolBar = new ToolBar(styled(new Button("Archive"), Styles.GHOST),
                styled(new Button("Delete"), Styles.GHOST), new Separator(Orientation.VERTICAL), filter[0], filter[1],
                grow(), search);

        ListView<String> mails = new ListView<>(FXCollections.observableArrayList("William Smith · Meeting tomorrow",
                "Alice Smith · Re: Project update", "Bob Johnson · Weekend plans",
                "Emily Davis · Re: Question about budget", "Michael Wilson · Important announcement",
                "Sarah Brown · Re: Feedback on proposal"));
        mails.getSelectionModel().selectFirst();
        Samples.bindSelection(mails.getSelectionModel());

        TextArea body = new TextArea(
                "Hi, let's have a meeting tomorrow to discuss the project.\n\nBest regards, William");
        body.setEditable(false);
        body.setWrapText(true);
        VBox.setVgrow(body, Priority.ALWAYS);
        VBox message = styled(new VBox(styled(new Label("Meeting tomorrow"), Styles.H4, Styles.BOLD),
                muted("William Smith · williamsmith@example.com"), body), Styles.P_3, Styles.GAP_2);

        SplitPane split = styled(new SplitPane(mails, message), "split-sample");
        split.setDividerPositions(0.4);
        VBox.setVgrow(split, Priority.ALWAYS);
        return styled(new VBox(header("Inbox", "6 messages"), toolBar, split), Styles.CARD, Styles.GAP_3);
    }

    private static VBox card(Node... nodes) {
        return styled(new VBox(nodes), Styles.CARD, Styles.GAP_6, "example-card");
    }

    private static Node header(String title, String description) {
        Label label = muted(description);
        label.setWrapText(true);
        return styled(new VBox(styled(new Label(title), Styles.H4, Styles.BOLD), label), Styles.GAP_1);
    }

    private static Node field(String label, TextField field) {
        return styled(new VBox(new Label(label), field), Styles.GAP_1);
    }

    private static Node stat(String title, String value, String change) {
        return styled(new VBox(muted(title), styled(new Label(value), Styles.H2, Styles.BOLD),
                styled(muted(change), Styles.SMALL)), Styles.GAP_1);
    }

    private static Region grow() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }
}
