package com.labpro.Controller;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import com.labpro.Courier.Gender;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

import java.net.URL;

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

		/* avatar */
		avatarView.setFitWidth(96);
		avatarView.setFitHeight(96);
		avatarView.setPreserveRatio(true);
		avatarView.setImage(loadAvatar(c, 96));
		avatarView.setClip(new Circle(48, 48, 48));   // lingkaran

		/* teks */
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
	}

	private Image loadAvatar(Courier c, double size) {

		// 1) coba foto milik user
		if (c.getPhotoPath() != null &&
				!c.getPhotoPath().isBlank() &&
				!c.getPhotoPath().equalsIgnoreCase("null")) {

			try {
				String p = c.getPhotoPath();
				if (!p.startsWith("file:") && !p.startsWith("http"))
					p = "file:" + p;
				Image img = new Image(p, size, size, true, true);
				if (!img.isError()) return img;           // sukses
			} catch (Exception ignore) { /* fallback */ }
		}

		// 2) fallback default berdasar gender
		String res;
		switch (c.getGender()) {
			case MALE:
				res = "/img/male.png";
				break;
			case FEMALE:
				res = "/img/female.png";
				break;
			default:
				res = "/img/neutral.png";
				break;
		}

		URL url = ProfileDialogController.class.getResource(res);
		return (url != null)
				? new Image(url.toString(), size, size, true, true)
				: new Image("file:",    size, size, true, true);
	}
}
