/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.frontend.taglib.clay.servlet.taglib;

import jakarta.servlet.jsp.JspException;

/**
 * @author Julien Castelain
 */
public class ImageCardTag extends VerticalCardTag {

	@Override
	public int doStartTag() throws JspException {
		if (getIcon() == null) {
			setIcon("camera");
		}

		if (getStickerIcon() == null) {
			setStickerIcon("document-image");
		}

		return super.doStartTag();
	}

	public void setImageCard(ImageCard imageCard) {
		setCardModel(imageCard);
	}

}