package org.demyo.service.exporting;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.the4thlaw.commons.exception.CommonException;
import org.the4thlaw.commons.services.exporting.IExporter;
import org.the4thlaw.commons.utils.io.FileUtils;

import com.github.springtestdbunit.annotation.DatabaseOperation;
import com.github.springtestdbunit.annotation.DatabaseSetup;

import org.demyo.service.impl.AbstractServiceTest;
import org.demyo.test.assertions.Assert;
import org.demyo.test.assertions.xml.ElementAssert;

/**
 * Tests for {@link Demyo2Exporter}.
 */
@DatabaseSetup(value = "/org/demyo/test/demyo-dbunit-standard.xml", type = DatabaseOperation.REFRESH)
class Demyo2ExporterIT extends AbstractServiceTest {
	private static final String SAMPLE_HTML_DESCRIPTION = "<p>Sample HTML description</p>";

	@Autowired
	@Qualifier("demyo2Exporter")
	private IExporter exporter;

	/**
	 * Tests the completeness of a Demyo 2+ export.
	 *
	 * @throws CommonException In case of export error.
	 * @throws IOException In case of I/O error.
	 */
	@Test
	void testExportCompleteness() throws CommonException, IOException {
		Path expFile = exporter.export();

		String expContent = Files.readString(expFile, StandardCharsets.UTF_8);
		FileUtils.deleteQuietly(expFile);

		ElementAssert documentAssert = Assert.assertThatXml(expContent);

		assertImages(documentAssert);
		assertPublishers(documentAssert);
		assertCollections(documentAssert);
		assertBindings(documentAssert);
		assertAuthors(documentAssert);
		assertSeries(documentAssert);
		assertTaxons(documentAssert);
		assertBookTypes(documentAssert);
		assertUniverses(documentAssert);
		assertAlbums(documentAssert);
		assertDerivativeTypes(documentAssert);
		assertDerivatives(documentAssert);
		assertOthers(documentAssert);
	}

	private void assertImages(ElementAssert documentAssert) {
		documentAssert.css("image")
				.hasSize(161)
				.byId(306)
				.exists()
				.hasAttribute("url", "dummy-image.jpg")
				.hasAttribute("description", "Lanfeust de Troy 5 - Couverture");
		documentAssert.xpathSingle("//album[@id=310]").hasAttribute("cover_id", "306");

		documentAssert.xpathSingle("//image[@id=309]")
				.hasAttribute("description", "Lanfeust de Troy 7 - Couverture (version n&b)");
		documentAssert.xpathSingle("//album[@id=312]/album-images/album-image")
				.hasAttribute("ref", "309");

		documentAssert.xpathSingle("//image[@id=139]")
				.hasAttribute("description", "Lanfeust de Troy 6 - Ex-Libris");
		documentAssert.xpathSingle("//derivative[@id=53]/derivative-images/derivative-image")
				.hasAttribute("ref", "139");
	}

	private void assertPublishers(ElementAssert documentAssert) {
		documentAssert.css("publisher")
				.hasSize(7)
				.byId(1)
				.hasAttribute("name", "Dargaud")
				.hasAttribute("website", "http://www.dargaud.com/")
				.hasAttribute("feed", "http://www.dargaud.com/actualites/news.aspx")
				.hasAttribute("logo_id", 5014);
		documentAssert.xpathSingle("//album[@id=306]")
				.hasAttribute("publisher_id", 4);
		documentAssert.xpathSingle("//publisher[@id=4]")
				.hasAttribute("history", SAMPLE_HTML_DESCRIPTION);
	}

	private void assertCollections(ElementAssert documentAssert) {
		// Note: can't test the feed, no-one offers it anymore at this level
		documentAssert.css("collection")
				.hasSize(36)
				.byId(90)
				.hasAttribute("name", "Fictions")
				.hasAttribute("website", "http://www.dargaud.com/front/albums/collections/collection.aspx?id=954")
				.hasAttribute("publisher_id", 1);
		documentAssert.xpathSingle("//collection[@id=38]")
				.hasAttribute("history", SAMPLE_HTML_DESCRIPTION);
		documentAssert.xpathSingle("//collection[@id=31]")
				.hasAttribute("logo_id", 7083);
	}

		private void assertBindings(ElementAssert documentAssert) {
		documentAssert.css("binding")
				.hasSize(3)
				.byId(1)
				.hasAttribute("name", "Cartonné");
	}

	private void assertAuthors(ElementAssert documentAssert) {
		documentAssert.css("author")
				.hasSize(41)
				.byId(119)
				.hasAttribute("name", "Tarquin")
				.hasAttribute("fname", "Didier")
				.hasAttribute("biography", SAMPLE_HTML_DESCRIPTION);
		documentAssert.xpathSingle("//author[@id=216]")
				.hasAttribute("nickname", "Fred");
		documentAssert.xpathSingle("//author[@id=282]")
				.hasAttribute("birth", "1937-03-14")
				.hasAttribute("death", "1976-01-21")
				.hasAttribute("country", "BEL");
		documentAssert.xpathSingle("//author[@id=311]")
				.hasAttribute("website", "https://seblamirand.blogspot.com/");
		documentAssert.xpathSingle("//author[@id=120]")
				.hasAttribute("portrait_id", 6737);
		documentAssert.xpathSingle("//author[@id=658]")
				.hasAttribute("pseudonym_of_id", 120);
	}

	private void assertSeries(ElementAssert documentAssert) {
		documentAssert.css("series")
				.hasSize(14)
				.byId(132)
				.hasAttribute("name", "Blame!")
				.hasAttribute("original_name", "BLAME!")
				.hasAttribute("universe_id", 18)
				.hasAttribute("location", "Salon, G5")
				.hasAttribute("completed", true)
				.hasAttribute("website", "http://en.wikipedia.org/wiki/Blame!");
		documentAssert.xpathSingle("//series[@id=142]")
				.hasAttribute("summary", SAMPLE_HTML_DESCRIPTION);
		documentAssert.xpathSingle("//series[@id=320]")
				.hasAttribute("comment", SAMPLE_HTML_DESCRIPTION);
	}

	private void assertTaxons(ElementAssert documentAssert) {
		documentAssert.css("taxon")
				.hasSize(23)
				.byId(21)
				.hasAttribute("name", "one shot")
				.hasAttribute("taxon_type", "TAG");
		documentAssert.xpath("//album[@id=653]/album-taxons/album-taxon")
				.hasSize(3)
				.at(0)
				.hasAttribute("ref", 5)
				.siblings()
				.at(0)
				.hasAttribute("ref", 10)
				.siblings()
				.at(1)
				.hasAttribute("ref", 128);
		documentAssert.xpath("//series[@id=69]/series-taxons/series-taxon")
				.hasSize(1)
				.at(0)
				.hasAttribute("ref", 5);
	}

	private void assertBookTypes(ElementAssert documentAssert) {
		documentAssert.css("book_type")
				.hasSize(4)
				.byId(3)
				.hasAttribute("name", "Roman")
				.hasAttribute("label_type", "NOVEL")
				.hasAttribute("description", SAMPLE_HTML_DESCRIPTION)
				.hasAttribute("field_config", "ALBUM_COLORIST,ALBUM_INKER");
		documentAssert.xpathSingle("//album[@id=306]")
				.hasAttribute("book_type_id", 1);
	}

	private void assertUniverses(ElementAssert documentAssert) {
		documentAssert.css("universe")
				.hasSize(5)
				.byId(8)
				.hasAttribute("name", "Mondes de Troy")
				.hasAttribute("logo_id", 7085);
		documentAssert.xpathSingle("//universe[@id=30]")
				.hasAttribute("description", SAMPLE_HTML_DESCRIPTION);
		documentAssert.xpath("//universe[@id=8]/universe-images/universe-image")
				.hasSize(1)
				.at(0)
				.hasAttribute("ref", 1091);
	}

	private void assertAlbums(ElementAssert documentAssert) {
		documentAssert.css("album")
				.hasSize(109)
				.byId(306)
				.hasAttribute("series_id", 69)
				.hasAttribute("cycle", 1)
				.hasAttribute("number", "1.0")
				.hasAttribute("number_suffix", "ré")
				.hasAttribute("title", "L'Ivoire du Magohamoth")
				.hasAttribute("original_publication", "1980-02-29")
				.hasAttribute("first_edition", "1994-10-01")
				.hasAttribute("this_edition", "1996-10-01")
				.hasAttribute("wishlist", false)
				.hasAttribute("binding_id", 1)
				.hasAttribute("cover_id", 302)
				.hasAttribute("comment", SAMPLE_HTML_DESCRIPTION)
				.hasAttribute("height", "320.0")
				.hasAttribute("width", "230.0")
				.hasAttribute("pages", 44)
				.hasAttribute("marked_as_first_edition", false);
		documentAssert.xpathSingle("//album[@id=1992]")
				.hasAttribute("printing", "2021-02-01");
		documentAssert.xpathSingle("//album[@id=796]")
				.hasAttribute("isbn", "978-2-30200-869-4")
				.hasAttribute("summary", SAMPLE_HTML_DESCRIPTION);
		documentAssert.xpathSingle("//album[@id=2892]")
				.hasAttribute("location", "Mezzanine, D3");
		documentAssert.xpathSingle("//album[@id=3962]")
				.hasAttribute("original_title", "Πλάτωνος Ἀπολογία Σωκράτους");
		documentAssert.xpathSingle("//album[@id=1024]")
				.hasAttribute("collection_id", 33);
		documentAssert.xpathSingle("//album[@id=2030]")
				.hasAttribute("purchase_price", "15.0")
				.hasAttribute("acquisition_date", "2022-05-02");
		documentAssert.xpathSingle("//album[@id=1128]")
				.hasAttribute("universe_id", 18);

		documentAssert.xpath("//album[@id=1520]/artists/artist")
				.hasSize(1)
				.at(0)
				.hasAttribute("ref", 875);
		documentAssert.xpath("//album[@id=1520]/writers/writer")
				.hasSize(2)
				.at(0)
				.hasAttribute("ref", 120);
		documentAssert.xpath("//album[@id=1520]/colorists/colorist")
				.hasSize(1)
				.at(0)
				.hasAttribute("ref", 730);
		documentAssert.xpath("//album[@id=1520]/inkers/inker")
				.hasSize(1)
				.at(0)
				.hasAttribute("ref", 876);
		documentAssert.xpath("//album[@id=3997]/translators/translator")
				.hasSize(1)
				.at(0)
				.hasAttribute("ref", 2115);
		documentAssert.xpath("//album[@id=3997]/cover-artists/cover-artist")
				.hasSize(1)
				.at(0)
				.hasAttribute("ref", 2116);
	}

	private void assertDerivativeTypes(ElementAssert documentAssert) {
		documentAssert.css("derivative_type")
				.hasSize(5)
				.byId(1)
				.hasAttribute("name", "Offset");
	}

	private void assertDerivatives(ElementAssert documentAssert) {
		documentAssert.css("derivative")
				.hasSize(43)
				.byId(433)
				.hasAttribute("series_id", 320)
				.hasAttribute("album_id", 1516)
				.hasAttribute("artist_id", 233)
				.hasAttribute("derivative_type_id", 2)
				.hasAttribute("colors", 3)
				.hasAttribute("source_id", 3)
				.hasAttribute("signed", true)
				.hasAttribute("authors_copy", true)
				.hasAttribute("restricted_sale", false)
				.hasAttribute("description", SAMPLE_HTML_DESCRIPTION)
				.hasAttribute("width", "160.0")
				.hasAttribute("height", "240.0")
				.hasAttribute("acquisition_date", "2019-02-02")
				.hasAttribute("purchase_price", "15.0");
		documentAssert.xpathSingle("//derivative[@id=113]")
				.hasAttribute("depth", "5.0");
		documentAssert.xpathSingle("//derivative[@id=54]")
				.hasAttribute("number", 267)
				.hasAttribute("total", 325);
		documentAssert.xpath("//derivative[@id=53]/derivative-images/derivative-image")
				.hasSize(1)
				.at(0)
				.hasAttribute("ref", 139);
	}

	private void assertOthers(ElementAssert documentAssert) {
		documentAssert.source()
				// Album prices
				.contains("<album_price album_id=\"313\" date=\"2010-09-26\" price=\"15.0\" />")

				// Derivative prices
				.contains("<derivative_price derivative_id=\"53\" date=\"2010-09-26\" price=\"30.0\" />")

				// Readers
				.contains("<reader id=\"1\" name=\"My Reader\" colour=\"#304ffe\">")
				.contains("<favourite-series ref=\"169\" />")
				.contains("<favourite-album ref=\"1362\" />")
				.contains("<reading-list-entry ref=\"1515\" />")

				// Configuration
				.contains(
						"<configuration-entry id=\"9\" config_key=\"language\" config_value=\"fr\" reader_id=\"1\" />");
	}
}
