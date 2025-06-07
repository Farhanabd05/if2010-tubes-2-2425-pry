package com.labpro.Controller;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import java.net.URL;

public class ProfileDialogController {

	@FXML private ImageView avatarView;
	@FXML private Label nameLabel, idLabel;
	@FXML private Label namaField, genderField, birthField, phoneField;
	@FXML private Label statusField, totalField;

	public void setCourier(Courier c) {

		/* ---------- avatar ---------- */
		double size = 96;
		avatarView.setFitWidth(size);
		avatarView.setFitHeight(size);
		avatarView.setPreserveRatio(true);
		avatarView.setImage(loadAvatar(c, size));
		avatarView.setClip(new Circle(size / 2, size / 2, size / 2));

		/* ---------- teks ---------- */
		nameLabel.setText(c.getName());
		idLabel.setText("ID: " + c.getId());
		namaField.setText(c.getName());
		genderField.setText(c.getGender().toString());
		birthField.setText(c.getBirthDate() == null ? "-" : c.getBirthDate().toString());
		phoneField.setText(c.getPhoneNumber() == null ? "-" : c.getPhoneNumber());

		if (c.isDeleted()) {
			statusField.setText("Deleted");
			statusField.getStyleClass().add("deleted");   // beri warna merah
		} else {
			statusField.setText("Active");
		}

		int total = Admin.getInstance()
				.getAllShipments()
				.getShipmentsByCourierId(c.getId())
				.size();
		totalField.setText(String.valueOf(total));
	}

	/* ---------- helper avatar ---------- */
	private Image loadAvatar(Courier c, double size) {

		/* 1. foto custom */
		if (c.getPhotoPath() != null && !c.getPhotoPath().isBlank()
				&& !"null".equalsIgnoreCase(c.getPhotoPath())) {
			try {
				String p = c.getPhotoPath();
				if (!p.startsWith("file:") && !p.startsWith("http"))
					p = "file:" + p;
				Image img = new Image(p, size, size, true, true);
				if (!img.isError()) return img;
			} catch (Exception ignore) {}
		}

		/* 2. fallback default */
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
		URL url = getClass().getResource(res);
		return (url != null)
				? new Image(url.toString(), size, size, true, true)
				: new Image("file:", size, size, true, true);   // transparan jika gagal
	}
}
