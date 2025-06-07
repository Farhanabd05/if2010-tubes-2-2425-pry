package com.labpro.Controller;

import com.labpro.Courier.Courier;
import com.labpro.Admin.Admin;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ProfileDialogController {

	@FXML private ImageView avatarView;
	@FXML private Label nameLabel;
	@FXML private Label idLabel;
	@FXML private Label namaField;
	@FXML private Label genderField;
	@FXML private Label birthField;
	@FXML private Label phoneField;
	@FXML private Label statusField;
	@FXML private Label totalField;

	public void setCourier(Courier c) {
		nameLabel.setText(c.getName());
		idLabel.setText("ID: " + c.getId());
		namaField.setText(c.getName());
		genderField.setText(c.getGender().toString());
		birthField.setText(c.getBirthDate() == null ? "-" : c.getBirthDate().toString());
		phoneField.setText(c.getPhoneNumber() == null ? "-" : c.getPhoneNumber());
		statusField.setText(c.isDeleted() ? "Deleted" : "Active");
		int total = Admin.getInstance()
				.getAllShipments()
				.getShipmentsByCourierId(c.getId())
				.size();
		totalField.setText(String.valueOf(total));
		if (c.getPhotoPath() != null) {
			avatarView.setImage(new Image("file:" + c.getPhotoPath()));
		}
	}
}
