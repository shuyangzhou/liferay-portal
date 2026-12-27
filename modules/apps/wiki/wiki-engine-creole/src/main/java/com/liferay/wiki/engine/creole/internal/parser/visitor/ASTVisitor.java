/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.engine.creole.internal.parser.visitor;

import com.liferay.wiki.engine.creole.internal.parser.ast.BoldTextNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.CollectionNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.ForcedEndOfLineNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.FormattedTextNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.HeadingNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.HorizontalNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.ImageNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.ItalicTextNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.LineNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.ListNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.NoWikiInlineNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.NoWikiSectionNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.OrderedListItemNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.OrderedListNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.ParagraphNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.ScapedNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.UnformattedTextNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.UnorderedListItemNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.UnorderedListNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.WikiPageNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.extension.TableOfContentsNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.link.LinkNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.link.interwiki.InterwikiLinkNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.table.TableDataNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.table.TableHeaderNode;
import com.liferay.wiki.engine.creole.internal.parser.ast.table.TableNode;

/**
 * @author Miguel Pastor
 */
public interface ASTVisitor {

	public void visit(BoldTextNode boldTextNode);

	public void visit(CollectionNode collectionNode);

	public void visit(ForcedEndOfLineNode forcedEndOfLineNode);

	public void visit(FormattedTextNode formattedTextNode);

	public void visit(HeadingNode headingNode);

	public void visit(HorizontalNode horizontalNode);

	public void visit(ImageNode imageNode);

	public void visit(InterwikiLinkNode interwikiLinkNode);

	public void visit(ItalicTextNode italicTextNode);

	public void visit(LineNode lineNode);

	public void visit(LinkNode linkNode);

	public void visit(ListNode linkNode);

	public void visit(NoWikiInlineNode noWikiInlineNode);

	public void visit(NoWikiSectionNode noWikiSectionNode);

	public void visit(OrderedListItemNode orderedListItemNode);

	public void visit(OrderedListNode orderedListNode);

	public void visit(ParagraphNode paragraphNode);

	public void visit(ScapedNode scapedNode);

	public void visit(TableDataNode tableDataNode);

	public void visit(TableHeaderNode tableHeaderNode);

	public void visit(TableNode tableNode);

	public void visit(TableOfContentsNode tableOfContentsNode);

	public void visit(UnformattedTextNode unformattedTextNode);

	public void visit(UnorderedListItemNode unorderedListItemNode);

	public void visit(UnorderedListNode unorderedListNode);

	public void visit(WikiPageNode wikiPageNode);

}