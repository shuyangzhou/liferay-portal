/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.web.internal.util;

import com.liferay.adaptive.media.image.html.AMImageHTMLTagFactory;
import com.liferay.commerce.product.model.CPAttachmentFileEntry;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.HtmlUtil;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Alec Sloan
 */
public class AdaptiveMediaCPMediaImpl extends CPMediaImpl {

	public AdaptiveMediaCPMediaImpl(
			AMImageHTMLTagFactory amImageHTMLTagFactory, long commerceAccountId,
			CPAttachmentFileEntry cpAttachmentFileEntry,
			ThemeDisplay themeDisplay)
		throws PortalException {

		super(commerceAccountId, cpAttachmentFileEntry, themeDisplay);

		HttpServletRequest httpServletRequest = themeDisplay.getRequest();

		String originalImgTag = StringBundler.concat(
			"<img aria-label=\"",
			HtmlUtil.escapeAttribute(
				cpAttachmentFileEntry.getTitle(httpServletRequest.getLocale())),
			"\" class=\"product-img\" src=\"",
			HtmlUtil.escapeAttribute(getURL()), "\" />");

		if (cpAttachmentFileEntry.isCDNEnabled()) {
			_adaptiveMediaImageHTMLTag = originalImgTag;
		}
		else {
			_adaptiveMediaImageHTMLTag = amImageHTMLTagFactory.create(
				originalImgTag, cpAttachmentFileEntry.fetchFileEntry());
		}
	}

	public String getAdaptiveMediaImageHTMLTag() {
		return _adaptiveMediaImageHTMLTag;
	}

	private final String _adaptiveMediaImageHTMLTag;

}