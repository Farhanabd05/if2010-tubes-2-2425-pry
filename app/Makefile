.PHONY: build run test test-local test-all-local clean all

# Download JavaFX SDK if needed
javafx-sdk:
	curl -L "https://download2.gluonhq.com/openjfx/17.0.1/openjfx-17.0.1_linux-x64_bin-sdk.zip" -o javafx-sdk.zip
	unzip -o javafx-sdk.zip
	rm javafx-sdk.zip

# Build with JavaFX
build:
	export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
	mvn clean package

# Run tests with JavaFX
test: javafx-sdk
	export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
	mvn test -Dtestfx.robot=glass -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw


# Run all test classes in labpro/test package
test-all-local:
	mvn compile
	@echo "Running all tests in com.labpro.test package..."
	@for test_class in $$(find target/classes/com/labpro/test -name "*.class" -exec basename {} .class \;); do \
		echo "Running $$test_class..."; \
		java -ea -cp target/classes com.labpro.test.$$test_class || echo "Test $$test_class failed or has no main method"; \
	done

# Run the application
run: javafx-sdk
	export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
	java --module-path "$$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml -jar target/courier-app-1.0-SNAPSHOT.jar

# Test Parcel Table UI
test-parcel-table: build
	export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
	java --module-path "$$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml \
	-cp target/classes com.labpro.test.ParcelTableTest

# Test Analytics Plugin
test-analytics-plugin: build
	export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
	java --module-path "$$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml \
	-cp target/classes com.labpro.test.AnalyticsPluginTest

test-main-controller: build
	export PATH_TO_FX="$(PWD)/javafx-sdk-17.0.1/lib" && \
	java --module-path "$$PATH_TO_FX" --add-modules javafx.controls,javafx.fxml \
	-cp target/classes com.labpro.Controller.MainController

# Clean the build artifacts
clean:
	mvn clean

# Build and run
all: build run