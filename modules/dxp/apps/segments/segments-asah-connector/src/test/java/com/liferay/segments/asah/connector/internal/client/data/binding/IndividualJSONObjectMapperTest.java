/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.asah.connector.internal.client.data.binding;

import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.segments.asah.connector.internal.client.model.Individual;
import com.liferay.segments.asah.connector.internal.client.model.Results;

import java.io.IOException;

import java.net.URL;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author David Arques
 */
public class IndividualJSONObjectMapperTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testMapToResults() throws Exception {
		Results<Individual> results = _individualJSONObjectMapper.mapToResults(
			_read("get-individuals.json"));

		Assert.assertEquals(2, results.getTotal());

		List<Individual> individuals = results.getItems();

		Individual individual = individuals.get(0);

		Assert.assertEquals("337338657439093764", individual.getId());

		List<Individual.DataSourceIndividualPK> dataSourceIndividualPKs =
			individual.getDataSourceIndividualPKs();

		Individual.DataSourceIndividualPK dataSourceIndividualPK =
			dataSourceIndividualPKs.get(0);

		Assert.assertEquals(
			"335470356976861111", dataSourceIndividualPK.getDataSourceId());
		Assert.assertEquals(
			"LIFERAY", dataSourceIndividualPK.getDataSourceType());

		List<String> individualPKs = dataSourceIndividualPK.getIndividualPKs();

		Assert.assertTrue(
			individualPKs.contains("bd537758-b907-f00f-91c2-b18dd46e3b32"));
		Assert.assertEquals(individualPKs.toString(), 13, individualPKs.size());

		Assert.assertEquals(
			dataSourceIndividualPKs.toString(), 8,
			dataSourceIndividualPKs.size());

		List<String> individualSegmentIds =
			individual.getIndividualSegmentIds();

		Assert.assertEquals("335470926072595570", individualSegmentIds.get(0));

		Assert.assertEquals(
			individualSegmentIds.toString(), 3, individualSegmentIds.size());
	}

	@Test(expected = IOException.class)
	public void testMapToResultsThrowsIOException() throws Exception {
		_individualJSONObjectMapper.mapToResults("invalid json");
	}

	@Test
	public void testMapToResultsWithNoResults() throws Exception {
		Results<Individual> results = _individualJSONObjectMapper.mapToResults(
			_read("get-individuals-no-results.json"));

		Assert.assertEquals(0, results.getTotal());

		List<Individual> individuals = results.getItems();

		Assert.assertEquals(individuals.toString(), 0, individuals.size());
	}

	private String _read(String fileName) throws Exception {
		Class<?> clazz = getClass();

		URL url = clazz.getResource(fileName);

		byte[] bytes = Files.readAllBytes(Paths.get(url.toURI()));

		return new String(bytes, StandardCharsets.UTF_8);
	}

	private static final IndividualJSONObjectMapper
		_individualJSONObjectMapper = new IndividualJSONObjectMapper();

}