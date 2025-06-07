package com.labpro.Controller;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import com.labpro.DataLoaderSaver.DataSaver;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;

public class CourierFormController {

	@FXML private TextField nameField;
	@FXML private ChoiceBox<Gender> genderChoice;
	@FXML private TextField phoneField;
	@FXML private DatePicker birthPicker;
	@FXML private TextField photoField;
	@FXML private Label errorLabel;

	private Courier target;
	private boolean editing;
	private Runnable onDone;

	@FXML private void initialize(){
		genderChoice.getItems().setAll(Gender.values());
		genderChoice.setValue(Gender.MALE); // default value
		; }

	public void setTarget(Courier c, boolean edit, Runnable whenDone){
		this.target=c; this.editing=edit; this.onDone=whenDone;
		if(edit && c!=null){
			nameField.setText(c.getName());
			genderChoice.setValue(c.getGender());
			phoneField.setText(c.getPhoneNumber());
			birthPicker.setValue(c.getBirthDate());
			photoField.setText(c.getPhotoPath());
		}
	}

	@FXML
	private void handleSave() {
		try {
			String name = nameField.getText().trim();
			if (!isNameUnique(name))
				throw new IllegalArgumentException("Name already used");

			Gender g     = genderChoice.getValue() == null ? Gender.MALE : genderChoice.getValue();
			String phone = phoneField.getText().trim();
			LocalDate bd = birthPicker.getValue();
			String photo = photoField.getText().isBlank() ? null : photoField.getText();

			if (editing) {
				target.setName(name);
				target.setGender(g);
				target.setPhoneNumber(phone);
				target.setBirthDate(bd);
				target.setPhotoPath(photo);
				Admin admin = Admin.getInstance();
				admin.updateCourier(target);
				// Simpan data ke file setelah form ditutup
				DataSaver.saveData(admin.getCurrentPath(), admin.getCurrentExt());
			} else {
				int nextId = Admin.getInstance()
						.getAllCouriers()
						.getLatestId() + 1;
				Courier c = new Courier(nextId, name, g, phone, photo, bd, false);
				Admin admin = Admin.getInstance();
				admin.addCourier(c);
				DataSaver.saveData(admin.getCurrentPath(), admin.getCurrentExt());
			}
			close();
		} catch (IllegalArgumentException ex) {
			showError(ex.getMessage());
		}
	}

	private void showError(String msg) {
		Alert al = new Alert(Alert.AlertType.ERROR);
		al.setHeaderText("Input Error");
		al.setContentText(msg);
		al.showAndWait();
	}


	private boolean isNameUnique(String nm){
		return Admin.getInstance().getAllCouriers().getAll().values().stream()
				.filter(c -> !editing || c.getId()!=target.getId())
				.noneMatch(c -> c.getName().equalsIgnoreCase(nm));
	}
	@FXML private void handleCancel(){ close(); }
	private void close(){
		((Stage)nameField.getScene().getWindow()).close();
		if(onDone!=null) onDone.run();
	}
	private void error(String m){ errorLabel.setText(m); }
}
