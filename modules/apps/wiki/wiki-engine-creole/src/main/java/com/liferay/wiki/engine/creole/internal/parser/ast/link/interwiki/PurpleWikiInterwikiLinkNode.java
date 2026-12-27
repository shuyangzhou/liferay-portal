/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.engine.creole.internal.parser.ast.link.interwiki;

/**
 * @author Miguel Pastor
 */
public class PurpleWikiInterwikiLinkNode extends InterwikiLinkNode {

	@Override
	public String getBaseURL() {
		return "http://purplewiki.blueoxen.net/cgi-bin/wiki.pl?";
	}

}