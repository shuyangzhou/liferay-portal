/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.util;

import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.VirtualHost;
import com.liferay.portal.kernel.service.VirtualHostLocalServiceUtil;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.kernel.util.HttpComponentsUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Noor Najjar
 */
public class CTPreviewURLUtil {

	public static String addPreviewCTCollectionId(
		long companyId, long ctCollectionId, String html) {

		if (html == null) {
			return null;
		}

		Matcher matcher = _urlAttributePattern.matcher(html);

		return matcher.replaceAll(
			matchResult -> {
				String value = matchResult.group(2);

				if (Objects.equals(matchResult.group(1), "srcset")) {
					Matcher srcsetMatcher = _srcsetCandidatePattern.matcher(
						value);

					value = srcsetMatcher.replaceAll(
						srcsetMatchResult -> {
							String previewURL = _getPreviewURL(
								companyId, ctCollectionId,
								srcsetMatchResult.group(1));

							return Matcher.quoteReplacement(
								previewURL + srcsetMatchResult.group(2));
						});
				}
				else {
					value = _getPreviewURL(companyId, ctCollectionId, value);
				}

				return Matcher.quoteReplacement(
					StringBundler.concat(
						matchResult.group(1), "=\"", value, "\""));
			});
	}

	public static String addUnifiedPreviewCTCollectionId(
		long companyId, String html, long leftCTCollectionId,
		long rightCTCollectionId) {

		StringBundler sb = new StringBundler();

		Matcher matcher = _removedImagePattern.matcher(html);

		int index = 0;

		while (matcher.find()) {
			sb.append(
				addPreviewCTCollectionId(
					companyId, rightCTCollectionId,
					html.substring(index, matcher.start())));
			sb.append(
				addPreviewCTCollectionId(
					companyId, leftCTCollectionId, matcher.group()));

			index = matcher.end();
		}

		sb.append(
			addPreviewCTCollectionId(
				companyId, rightCTCollectionId, html.substring(index)));

		return sb.toString();
	}

	public static boolean isDocumentURL(long companyId, String url) {
		if (_getDocumentURLMatcher(companyId, url) != null) {
			return true;
		}

		return false;
	}

	public static String removePreviewCTCollectionId(
		long ctCollectionId, String text) {

		if ((text == null) || !text.contains("previewCTCollectionId=")) {
			return text;
		}

		Pattern pattern = Pattern.compile(
			"(\\?|&(?:amp;)?)previewCTCollectionId=" + ctCollectionId +
				"(?!\\d)(&(?:amp;)?)?");

		Matcher matcher = pattern.matcher(text);

		return matcher.replaceAll(
			matchResult -> {
				if (matchResult.group(2) == null) {
					return StringPool.BLANK;
				}

				return matchResult.group(1);
			});
	}

	private static Matcher _getDocumentURLMatcher(long companyId, String url) {
		Matcher matcher = _documentURLPattern.matcher(url);

		if (!matcher.lookingAt()) {
			return null;
		}

		String host = matcher.group(1);

		if (((host != null) &&
			 !PortalUtil.isValidPortalDomain(companyId, host)) ||
			!Objects.equals(matcher.group(2), PortalUtil.getPathContext())) {

			return null;
		}

		return matcher;
	}

	private static String _getPreviewURL(
		long companyId, long ctCollectionId, String url) {

		Matcher matcher = _getDocumentURLMatcher(companyId, url);

		if (matcher == null) {
			return url;
		}

		String virtualHostname = matcher.group(1);

		if (virtualHostname != null) {
			VirtualHost virtualHost =
				VirtualHostLocalServiceUtil.fetchVirtualHost(virtualHostname);

			if ((virtualHost == null) ||
				(virtualHost.getCompanyId() == companyId)) {

				url = HttpComponentsUtil.removeDomain(url);
			}
		}

		String decodedURL = StringUtil.replace(
			url, StringPool.AMPERSAND_ENCODED, StringPool.AMPERSAND);

		if (Validator.isNotNull(
				HttpComponentsUtil.getParameter(
					decodedURL, "previewCTCollectionId", false))) {

			url = HttpComponentsUtil.removeParameter(
				decodedURL, "previewCTCollectionId");
		}

		url = HttpComponentsUtil.addParameter(
			url, "p_l_mode", Constants.PREVIEW);

		return HttpComponentsUtil.addParameter(
			url, "previewCTCollectionId", ctCollectionId);
	}

	private static final Pattern _documentURLPattern = Pattern.compile(
		"(?:https?://([^/:\"]+)(?::\\d+)?)?(.*?)/(?:documents/" +
			"(?:\\d+|d|portlet_file_entry)(?=[/?#]|$)|" +
				"o/adaptive-media/image/\\d+/)");
	private static final Pattern _removedImagePattern = Pattern.compile(
		"<img\\b[^>]*\\bchangeType=\"diff-removed-image\"[^>]*>");
	private static final Pattern _srcsetCandidatePattern = Pattern.compile(
		"([^\\s,](?:\\S*[^\\s,])?)((?:\\s+[^\\s,][^,]*)?)");
	private static final Pattern _urlAttributePattern = Pattern.compile(
		"(href|src|srcset)=\"([^\"]*)\"");

}