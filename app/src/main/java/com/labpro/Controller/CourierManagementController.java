package com.labpro.Controller;

import com.labpro.Admin.Admin;
import com.labpro.Courier.Courier;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CourierManagementController {

	@FXML private TableView<Courier> courierTable;
	@FXML private TableColumn<Courier,Void>  photoCol;
	@FXML private TableColumn<Courier,String> nameCol;
	@FXML private TableColumn<Courier,String> totalCol;
	@FXML private TableColumn<Courier,String> genderCol;
	@FXML private TableColumn<Courier,String> dobCol;
	@FXML private TableColumn<Courier,String> activeCol;
	@FXML private TableColumn<Courier,Void>  actionCol;
	@FXML private Label totalLabel;
	@FXML private Pagination pagination;

	private final ObservableList<Courier> master = FXCollections.observableArrayList();
	private final ObservableList<Courier> pageData = FXCollections.observableArrayList();
	private static final int ROWS_PER_PAGE = 10;

	@FXML
	private void initialize() {
		// set restriction
		courierTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		nameCol   .setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getName()));
		genderCol .setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getGender().toString()));
		dobCol    .setCellValueFactory(d -> {
			String t = d.getValue().getBirthDate()==null ? "-" :
					d.getValue().getBirthDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
			return new ReadOnlyStringWrapper(t);
		});
		activeCol .setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().isDeleted() ? "NO" : "YES"));

		totalCol .setCellValueFactory(d -> {
			int n = Admin.getInstance()
					.getAllShipments()
					.getShipmentsByCourierId(d.getValue().getId())
					.size();
			return new ReadOnlyStringWrapper(String.valueOf(n));
		});

		photoCol.setCellFactory(col -> new TableCell<>() {

			private final ImageView iv = new ImageView();
			{ iv.setFitWidth(32); iv.setFitHeight(32); iv.setPreserveRatio(true); }

			@Override
			protected void updateItem(Void v, boolean empty) {
				super.updateItem(v, empty);

				TableRow<Courier> row = getTableRow();
				if (empty || row == null || row.getItem() == null) {
					setGraphic(null);
					return;
				}

				Courier c = row.getItem();
				Image img;

				/* pakai foto user jika ada dan ≠ "null" */
				if (c.getPhotoPath() != null && !c.getPhotoPath().isBlank()
						&& !c.getPhotoPath().equalsIgnoreCase("null")) {
					try {
						img = new Image(c.getPhotoPath(), 32, 32, true, true);
						if (img.isError()) throw new IllegalArgumentException();
					} catch (Exception e) {
						img = loadDefault(c);   // fallback
					}
				} else {
					img = loadDefault(c);
				}

				iv.setImage(img);
				setGraphic(iv);
			}

			private Image loadDefault(Courier c) {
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
				URL url = CourierManagementController.class.getResource(res);
				if (url == null) {
					System.err.println("Default image not found: " + res);
					res = "/img/neutral.png"; // fallback to neutral
				}
				return new Image(CourierManagementController.class.getResource(res).toString(), 32, 32, true, true);
			}
		});

		actionCol.setCellFactory(col -> new TableCell<>() {
			private final Button edit = new Button("✎");
			private final Button del  = new Button("🗑");
			{ edit.setStyle("-fx-font-size:10;"); del.setStyle("-fx-font-size:10;"); }

			{ edit.setOnAction(e -> openForm(getRowCourier(), true));
				del .setOnAction(e -> softDelete(getRowCourier())); }

			@Override protected void updateItem(Void v, boolean empty) {
				super.updateItem(v, empty);

				TableRow<Courier> row = getTableRow();
				if (empty || row == null || row.getItem() == null) {
					setGraphic(null);
					return;
				}
				setGraphic(new HBox(4, edit, del));
			}
			private Courier getRowCourier() {
				TableRow<Courier> r = getTableRow();
				return (r == null) ? null : r.getItem();
			}
		});

		courierTable.setRowFactory(tv -> {
			TableRow<Courier> r = new TableRow<>();
			r.setOnMouseClicked(e -> {
				if (e.getClickCount() == 2 && !r.isEmpty()) showDetail(r.getItem());
			});
			return r;
		});

		courierTable.setItems(pageData);
		courierTable.setPadding(new Insets(0,0,0,0));
		courierTable.setFixedCellSize(35);                // tinggi 1 baris ±28 px
		double header = 28;                               // tinggi header
		double h = header + ROWS_PER_PAGE * courierTable.getFixedCellSize();
		courierTable.setPrefHeight(h);
		courierTable.setMinHeight(h);
		courierTable.setMaxHeight(h);
		loadMasterAndPaginate();
	}

	public void loadMasterAndPaginate() {
		master.setAll(Admin.getInstance().getAllCouriers().getAll().values());
		totalLabel.setText("Total kurir = " + master.size());
		int pages = (int) Math.ceil((double) master.size()/ROWS_PER_PAGE);
		pagination.setPageCount(Math.max(pages,1));
		pagination.setPageFactory(this::createPage);
		updatePage(0);
	}

	private VBox createPage(int pageIndex){
		updatePage(pageIndex);
		return new VBox();  // dummy node
	}
	private void updatePage(int index){
		int from=index*ROWS_PER_PAGE;
		int to = Math.min(from+ROWS_PER_PAGE, master.size());
		pageData.setAll(master.subList(from,to));
	}

	@FXML
	private void handleAddCourier(){ openForm(null,false); }

	private void openForm(Courier target, boolean editing){
		try{
			FXMLLoader fx = new FXMLLoader(getClass().getResource("/fxml/courierform.fxml"));
			Parent root   = fx.load();
			CourierFormController cf = fx.getController();
			cf.setTarget(target, editing, this::loadMasterAndPaginate);
			Stage st = new Stage();
			st.setTitle(editing? "Edit Courier" : "Add Courier");
			st.initModality(Modality.APPLICATION_MODAL);
			st.setScene(new Scene(root, 400, 350));
			st.showAndWait();
		}catch(Exception ex){ ex.printStackTrace(); }
	}

	private void softDelete(Courier c){
		if (c == null) return;
		Admin.getInstance().softDeleteCourier(c.getId());
		loadMasterAndPaginate();
	}

	private void showDetail(Courier c) {
		try {
			FXMLLoader fx = new FXMLLoader(getClass().getResource("/fxml/profile_dialog.fxml"));
			Parent root   = fx.load();
			ProfileDialogController pc = fx.getController();
			pc.setCourier(c);
			Stage st = new Stage();
			st.setTitle("Courier Detail");
			st.initModality(Modality.APPLICATION_MODAL);
			st.setScene(new Scene(root));
			st.showAndWait();
		} catch (Exception ex) { ex.printStackTrace(); }
	}
}
