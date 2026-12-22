/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.marketplace.app.manager.web.internal.util;

import com.liferay.marketplace.app.manager.web.internal.constants.BundleStateConstants;
import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;

import java.util.ArrayList;
import java.util.Dictionary;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.osgi.framework.Bundle;
import org.osgi.framework.Constants;

/**
 * @author Ryan Park
 */
public class MarketplaceAppManagerSearchUtil {

	public static List<Object> getResults(
		List<Bundle> bundles, String keywords, Locale locale) {

		List<Object> results = new ArrayList<>();

		Pattern keywordsPattern = _getKeywordsPattern(keywords);

		// App display

		List<AppDisplay> appDisplays = AppDisplayFactoryUtil.getAppDisplays(
			bundles, StringPool.BLANK, BundleStateConstants.ANY, locale);

		for (AppDisplay appDisplay : appDisplays) {
			if (!_hasAppDisplayKeywordsMatch(appDisplay, keywordsPattern)) {
				continue;
			}

			results.add(appDisplay);
		}

		// Bundle

		for (Bundle bundle : bundles) {
			if (!_hasBundleKeywordsMatch(bundle, keywordsPattern)) {
				continue;
			}

			results.add(bundle);
		}

		return results;
	}

	private static boolean _containsMatches(Pattern pattern, String string) {
		if (string == null) {
			return false;
		}

		Matcher matcher = pattern.matcher(string);

		return matcher.find();
	}

	private static Pattern _getKeywordsPattern(String keywords) {
		keywords = StringUtil.removeChars(
			keywords, CharPool.APOSTROPHE, CharPool.QUOTE);

		List<String> quotedKeywords = new ArrayList<>();

		for (String keyword : StringUtil.split(keywords, CharPool.SPACE)) {
			if (keyword.isEmpty()) {
				continue;
			}

			quotedKeywords.add(Pattern.quote(keyword));
		}

		return Pattern.compile(
			StringUtil.merge(quotedKeywords, StringPool.PIPE),
			Pattern.CASE_INSENSITIVE);
	}

	private static boolean _hasAppDisplayKeywordsMatch(
		AppDisplay appDisplay, Pattern keywordsPattern) {

		if (_containsMatches(keywordsPattern, appDisplay.getDisplayTitle()) ||
			_containsMatches(keywordsPattern, appDisplay.getDescription())) {

			return true;
		}

		return false;
	}

	private static boolean _hasBundleKeywordsMatch(
		Bundle bundle, Pattern keywordsPattern) {

		if (_containsMatches(keywordsPattern, bundle.getSymbolicName())) {
			return true;
		}

		Dictionary<String, String> headers = bundle.getHeaders(
			StringPool.BLANK);

		String bundleDescription = headers.get(Constants.BUNDLE_DESCRIPTION);

		if (_containsMatches(keywordsPattern, bundleDescription)) {
			return true;
		}

		String bundleName = headers.get(Constants.BUNDLE_NAME);

		return _containsMatches(keywordsPattern, bundleName);
	}

}