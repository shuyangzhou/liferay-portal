/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.translation.translator.deepl.internal.translator;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.module.configuration.ConfigurationException;
import com.liferay.portal.kernel.servlet.HttpHeaders;
import com.liferay.portal.kernel.settings.CompanyServiceSettingsLocator;
import com.liferay.portal.kernel.url.URLBuilder;
import com.liferay.portal.kernel.util.ContentTypes;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.Http;
import com.liferay.portal.kernel.util.MapUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.security.key.secret.SecretContextFactory;
import com.liferay.portal.security.key.secret.SecretResolver;
import com.liferay.translation.exception.TranslatorException;
import com.liferay.translation.translator.BaseTranslator;
import com.liferay.translation.translator.Translator;
import com.liferay.translation.translator.TranslatorPacket;
import com.liferay.translation.translator.deepl.internal.configuration.DeepLTranslatorConfiguration;

import jakarta.ws.rs.core.Response;

import java.io.IOException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Yasuyuki Takeo
 * @author Roberto Díaz
 */
@Component(service = Translator.class)
public class DeepLTranslator extends BaseTranslator {

	@Override
	public boolean isEnabled(long companyId) throws ConfigurationException {
		DeepLTranslatorConfiguration deepLTranslatorConfiguration =
			_configurationProvider.getCompanyConfiguration(
				DeepLTranslatorConfiguration.class, companyId);

		return deepLTranslatorConfiguration.enabled();
	}

	@Override
	public TranslatorPacket translate(TranslatorPacket translatorPacket)
		throws PortalException {

		DeepLTranslatorConfiguration deepLTranslatorConfiguration =
			_configurationProvider.getCompanyConfiguration(
				DeepLTranslatorConfiguration.class,
				translatorPacket.getCompanyId());

		if (!deepLTranslatorConfiguration.enabled()) {
			return translatorPacket;
		}

		List<String> supportedLanguageCodes = _getSupportedLanguageCodes(
			translatorPacket.getCompanyId(), deepLTranslatorConfiguration);

		String targetLanguageCode = StringUtil.toUpperCase(
			_getTargetLanguageCode(translatorPacket.getTargetLanguageId()));

		if (!supportedLanguageCodes.contains(targetLanguageCode)) {
			throw new TranslatorException(
				StringBundler.concat(
					"Target language code ", targetLanguageCode,
					" is not among the supported language codes: ",
					StringUtil.merge(
						supportedLanguageCodes, StringPool.COMMA_AND_SPACE)));
		}

		Map<String, String> translatedFieldsMap = _translateFieldsMap(
			translatorPacket.getCompanyId(), deepLTranslatorConfiguration,
			translatorPacket.getFieldsMap(), translatorPacket.getHTMLMap(),
			StringUtil.toUpperCase(
				getLanguageCode(translatorPacket.getSourceLanguageId())),
			targetLanguageCode);

		return new TranslatorPacket() {

			@Override
			public long getCompanyId() {
				return translatorPacket.getCompanyId();
			}

			@Override
			public Map<String, String> getFieldsMap() {
				return translatedFieldsMap;
			}

			@Override
			public Map<String, Boolean> getHTMLMap() {
				return translatorPacket.getHTMLMap();
			}

			@Override
			public String getSourceLanguageId() {
				return translatorPacket.getSourceLanguageId();
			}

			@Override
			public String getTargetLanguageId() {
				return translatorPacket.getTargetLanguageId();
			}

		};
	}

	@Override
	protected String getLanguageCode(String languageId) {
		if (StringUtil.endsWith(languageId, "ES")) {
			return "es";
		}

		return super.getLanguageCode(languageId);
	}

	private List<List<String>> _getKeyBatches(
		Map<String, String> fieldsMap, List<String> keys) {

		List<List<String>> keyBatches = new ArrayList<>();

		List<String> curKeys = new ArrayList<>();
		int length = 0;

		for (String key : keys) {
			String text = fieldsMap.get(key);

			if (Validator.isBlank(text)) {
				continue;
			}

			length += text.length();

			if (keyBatches.isEmpty() || (curKeys.size() == _MAX_TEXTS_COUNT) ||
				(length > _MAX_TEXTS_LENGTH)) {

				curKeys = new ArrayList<>();
				length = text.length();

				keyBatches.add(curKeys);
			}

			curKeys.add(key);
		}

		return keyBatches;
	}

	private List<String> _getSupportedLanguageCodes(
			long companyId,
			DeepLTranslatorConfiguration deepLTranslatorConfiguration)
		throws PortalException {

		Http.Options options = new Http.Options();

		options.setMethod(Http.Method.GET);

		return JSONUtil.toList(
			_jsonFactory.createJSONArray(
				_invoke(
					companyId, deepLTranslatorConfiguration, options,
					URLBuilder.create(
						deepLTranslatorConfiguration.validateLanguageURL()
					).addParameter(
						"type", "target"
					).build())),
			jsonObject -> jsonObject.getString("language"), _log);
	}

	private String _getTargetLanguageCode(String languageId) {
		if (StringUtil.startsWith(languageId, "en") ||
			StringUtil.startsWith(languageId, "pt")) {

			return StringUtil.replace(
				languageId, CharPool.UNDERLINE, CharPool.DASH);
		}

		if (StringUtil.startsWith(languageId, "zh")) {
			if (StringUtil.endsWith(languageId, "TW")) {
				return "zh-HANT";
			}

			return "zh-HANS";
		}

		return getLanguageCode(languageId);
	}

	private String _getUserAgent(String userAgent) {
		if (Validator.isNull(userAgent)) {
			return "Liferay";
		}

		return userAgent;
	}

	private String _invoke(
			long companyId,
			DeepLTranslatorConfiguration deepLTranslatorConfiguration,
			Http.Options options, String url)
		throws PortalException {

		String json = null;

		String authKey = _secretResolver.resolve(
			companyId,
			SecretContextFactory.fromSettings(
				"authKey",
				new CompanyServiceSettingsLocator(
					companyId, DeepLTranslatorConfiguration.class.getName())),
			deepLTranslatorConfiguration.authKey());

		options.addHeader(
			HttpHeaders.AUTHORIZATION, "DeepL-Auth-Key " + authKey);

		options.addHeader(
			HttpHeaders.USER_AGENT,
			_getUserAgent(deepLTranslatorConfiguration.userAgent()));
		options.setLocation(url);

		try {
			json = _http.URLtoString(options);
		}
		catch (IOException ioException) {
			throw new TranslatorException(ioException);
		}

		Http.Response response = options.getResponse();

		Response.Status status = Response.Status.fromStatusCode(
			response.getResponseCode());

		if (status == Response.Status.OK) {
			return json;
		}

		throw new TranslatorException("HTTP response status " + status);
	}

	private void _translate(
			long companyId,
			DeepLTranslatorConfiguration deepLTranslatorConfiguration,
			boolean html, List<String> keys, String sourceLanguageCode,
			String targetLanguageCode, Map<String, String> translatedFieldsMap)
		throws PortalException {

		JSONObject requestJSONObject = _jsonFactory.createJSONObject();

		if (html) {
			requestJSONObject.put("tag_handling", "html");
		}

		requestJSONObject.put(
			"source_lang", sourceLanguageCode
		).put(
			"target_lang", targetLanguageCode
		).put(
			"text", JSONUtil.toJSONArray(keys, translatedFieldsMap::get, _log)
		);

		Http.Body body = new Http.Body(
			requestJSONObject.toString(), ContentTypes.APPLICATION_JSON,
			"UTF-8");

		Http.Options options = new Http.Options();

		options.addHeader(
			HttpHeaders.CONTENT_TYPE, ContentTypes.APPLICATION_JSON);

		options.setBody(body);
		options.setMethod(Http.Method.POST);

		JSONObject jsonObject = _jsonFactory.createJSONObject(
			_invoke(
				companyId, deepLTranslatorConfiguration, options,
				deepLTranslatorConfiguration.url()));

		JSONArray jsonArray = jsonObject.getJSONArray("translations");

		for (int i = 0; i < keys.size(); i++) {
			JSONObject translationJSONObject = jsonArray.getJSONObject(i);

			translatedFieldsMap.put(
				keys.get(i), translationJSONObject.getString("text"));
		}
	}

	private Map<String, String> _translateFieldsMap(
			long companyId,
			DeepLTranslatorConfiguration deepLTranslatorConfiguration,
			Map<String, String> fieldsMap, Map<String, Boolean> htmlMap,
			String sourceLanguageCode, String targetLanguageCode)
		throws PortalException {

		Map<String, String> translatedFieldsMap = new HashMap<>(fieldsMap);

		Map<Boolean, List<String>> keysMap = MapUtil.toPartitionMap(
			new ArrayList<>(fieldsMap.keySet()),
			key -> GetterUtil.getBoolean(htmlMap.get(key)));

		for (Map.Entry<Boolean, List<String>> entry : keysMap.entrySet()) {
			for (List<String> keys :
					_getKeyBatches(fieldsMap, entry.getValue())) {

				_translate(
					companyId, deepLTranslatorConfiguration, entry.getKey(),
					keys, sourceLanguageCode, targetLanguageCode,
					translatedFieldsMap);
			}
		}

		return translatedFieldsMap;
	}

	private static final int _MAX_TEXTS_COUNT = 50;

	private static final int _MAX_TEXTS_LENGTH = 32000;

	private static final Log _log = LogFactoryUtil.getLog(
		DeepLTranslator.class);

	@Reference
	private ConfigurationProvider _configurationProvider;

	@Reference
	private Http _http;

	@Reference
	private JSONFactory _jsonFactory;

	@Reference
	private SecretResolver _secretResolver;

}