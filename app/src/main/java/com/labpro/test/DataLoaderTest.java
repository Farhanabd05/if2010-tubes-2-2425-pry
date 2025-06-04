package com.labpro.test;
import com.labpro.DataLoaderSaver.DataLoader;
/**
 * DataLoaderTest menguji metode loadData().
 * Jalankan dengan: mvn compile && mvn exec:java -Dexec.mainClass="com.labpro.test.DataLoaderTest" -Dexec.args="-ea"
 */
public class DataLoaderTest {
    public static void main(String[] args) {
        // build path ke direktori resources/testdata
        StringBuilder pathBuilder = new StringBuilder();
        pathBuilder.append(System.getProperty("user.dir"))
                   .append("/src/main/resources/data/testdata");
        String testDataPath = pathBuilder.toString();
        // 1) Ketika folder tidak ada / file XML tidak ditemukan:
        boolean resultInvalid = DataLoader.loadData("folder_tidak_ada", "XML");
        assert !resultInvalid : "loadData seharusnya false jika folder/file XML tidak valid";

        // 2) Siapkan direktori uji (misalnya resources/testdata/) 
        //    di mana terdapat: couriers.xml, parcels.xml, shipments.xml
        boolean resultValid = DataLoader.loadData(testDataPath, "XML");
        assert resultValid : "loadData seharusnya true jika folder/file XML ada dan valid";

        System.out.println("DataLoaderTest selesai. Semua assert berhasil.");
    }
}
