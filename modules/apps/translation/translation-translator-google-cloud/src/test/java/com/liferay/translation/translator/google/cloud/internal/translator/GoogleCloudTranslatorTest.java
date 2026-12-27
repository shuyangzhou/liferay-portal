/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.translation.translator.google.cloud.internal.translator;

import com.google.cloud.translate.Translate;
import com.google.cloud.translate.Translation;

import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.LinkedHashMapBuilder;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.translation.translator.TranslatorPacket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class GoogleCloudTranslatorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetTranslatedFieldsMapWhenFieldsAreHTMLAndPlainText() {
		String htmlText = "<p>First line</p>";
		String plainText = "First line\nSecond line";

		Map<String, String> fieldsMap = HashMapBuilder.put(
			"htmlField", htmlText
		).put(
			"plainField", plainText
		).build();

		Assert.assertEquals(
			fieldsMap,
			_getTranslatedFieldsMap(
				fieldsMap, Collections.singletonMap("htmlField", true)));

		Assert.assertEquals(
			HashMapBuilder.put(
				Translate.TranslateOption.format("html"),
				Collections.singletonList(htmlText)
			).put(
				Translate.TranslateOption.format("text"),
				Collections.singletonList(plainText)
			).build(),
			_formatTexts);
	}

	@Test
	public void testGetTranslatedFieldsMapWhenFieldsExceedOneRequest() {
		Map<String, String> fieldsMap = new LinkedHashMap<>();

		for (int i = 0; i < 129; i++) {
			fieldsMap.put("field" + i, "text" + i);
		}

		_testGetTranslatedFieldsMapWhenFieldsExceedOneRequest(fieldsMap);

		_testGetTranslatedFieldsMapWhenFieldsExceedOneRequest(
			LinkedHashMapBuilder.put(
				"field1", RandomTestUtil.randomString(20000)
			).put(
				"field2", RandomTestUtil.randomString(20000)
			).build());
	}

	private Translation _createTranslation(String translatedText) {
		Translation translation = Mockito.mock(Translation.class);

		Mockito.when(
			translation.getTranslatedText()
		).thenReturn(
			translatedText
		);

		return translation;
	}

	private TranslatorPacket _createTranslatorPacket(
		Map<String, String> fieldsMap, Map<String, Boolean> htmlMap) {

		return new TranslatorPacket() {

			@Override
			public long getCompanyId() {
				return RandomTestUtil.randomLong();
			}

			@Override
			public Map<String, String> getFieldsMap() {
				return fieldsMap;
			}

			@Override
			public Map<String, Boolean> getHTMLMap() {
				return htmlMap;
			}

			@Override
			public String getSourceLanguageId() {
				return RandomTestUtil.randomString();
			}

			@Override
			public String getTargetLanguageId() {
				return RandomTestUtil.randomString();
			}

		};
	}

	private Map<String, String> _getTranslatedFieldsMap(
		Map<String, String> fieldsMap, Map<String, Boolean> htmlMap) {

		return ReflectionTestUtil.invoke(
			new GoogleCloudTranslator(), "_getTranslatedFieldsMap",
			new Class<?>[] {
				String.class, String.class, Translate.class,
				TranslatorPacket.class
			},
			RandomTestUtil.randomString(), RandomTestUtil.randomString(),
			ProxyUtil.newProxyInstance(
				Translate.class.getClassLoader(),
				new Class<?>[] {Translate.class},
				(proxy, method, args) -> {
					List<String> texts = (List<String>)args[0];
					Translate.TranslateOption[] translateOptions =
						(Translate.TranslateOption[])args[1];

					_formatTexts.put(translateOptions[0], texts);

					_requestTexts.add(texts);

					return TransformUtil.transform(
						texts, this::_createTranslation);
				}),
			_createTranslatorPacket(fieldsMap, htmlMap));
	}

	private void _testGetTranslatedFieldsMapWhenFieldsExceedOneRequest(
		Map<String, String> fieldsMap) {

		_requestTexts.clear();

		Assert.assertEquals(
			fieldsMap,
			_getTranslatedFieldsMap(fieldsMap, Collections.emptyMap()));

		Assert.assertEquals(
			new ArrayList<>(fieldsMap.values()),
			ListUtil.concat(_requestTexts.get(0), _requestTexts.get(1)));
		Assert.assertEquals(_requestTexts.toString(), 2, _requestTexts.size());
	}

	private final Map<Translate.TranslateOption, List<String>> _formatTexts =
		new HashMap<>();
	private final List<List<String>> _requestTexts = new ArrayList<>();

}