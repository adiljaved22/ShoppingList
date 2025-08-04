package com.example.listapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


data class Shoppingitem(
    var id: Int,
    var Name: String,
    var Quantity: Int,
    var isediting: Boolean = false
)

@Composable
fun ShoppingListApp() {

    var sitems by remember { mutableStateOf(listOf<Shoppingitem>()) }


    var dialogbox by remember { mutableStateOf(false) }


    var ItemsName by remember { mutableStateOf("") }
    var ItemsQuantity by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().systemBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.padding(5.dp))


        Button(onClick = { dialogbox = true }) {
            Text("Add Items")
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(sitems) { currentItem ->
                if (currentItem.isediting) {

                    Shoppingitemedit(
                        ItemTobeEdit = currentItem,
                        oneditcomplete = { editedname, editedquantity ->
                    /*        Yahaan phir se map chal raha hai:

                            if condition check karta hai: id match hui ya nahi

                                    Jis item ki id == currentItem.id hoti hai, uska:

                            Name aur Quantity update hoti hai

                                    isediting = false kiya jata hai taake edit mode se nikle

                            Baaki sab items unchanged rehte hain*/
                            sitems = sitems.map {
                                if (it.id == currentItem.id) {
                                    it.copy(
                                        Name = editedname,
                                        Quantity = editedquantity,
                                        isediting = false
                                    )
                                } else it
                            }
                        }
                    )
                } else {
                  
                    ShoppingListItem(
                        item = currentItem,
                        oneditclick = {
                      /*      Tum loop kar rahay ho har item pe (map)

                            Sirf uss item ko isediting = true banate ho jiska id == currentItem.id

                            Baaki sab ko isediting = false (kyunki id match nahi hui)*/
                            sitems = sitems.map {
                                it.copy(isediting = it.id == currentItem.id)
                            }
                        },
                        ondeleteclick = {
                            /*filter { condition } = keep only items that pass the condition

                            Humein chahiye wo item hatana jiska id match karta hai

                                    So we keep only those where id != currentItem.id
*/

                            sitems = sitems.filter { it.id != currentItem.id }
                        }
                    )
                }
            }
        }
    }

    // Dialog box ka UI
    if (dialogbox) {
        AlertDialog(
            onDismissRequest = { dialogbox = false },
            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(onClick = {
                        if (ItemsName.isNotBlank()) {
                            val newitem = Shoppingitem(
                                id = sitems.size + 1,
                                Name = ItemsName,
                                Quantity = ItemsQuantity.toInt(),
                            )
                            sitems = sitems + newitem
                            dialogbox = false
                            ItemsName = ""
                            ItemsQuantity = ""
                        }
                    }) {
                        Text("Add")
                    }

                    Button(onClick = { dialogbox = false }) {
                        Text("Cancel")
                    }
                }
            },
            title = {
                Text(" Add Shopping Item")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = ItemsName,
                        onValueChange = { ItemsName = it },
                        singleLine = true,
                        label = { Text("Enter Name") })

                    OutlinedTextField(
                        value = ItemsQuantity,
                        onValueChange = { ItemsQuantity = it },
                        singleLine = true,
                        label = { Text("Enter Quantity") })
                }
            }
        )
    }
}

@Composable
fun Shoppingitemedit(ItemTobeEdit: Shoppingitem, oneditcomplete: (String, Int) -> Unit) {
    var editname by remember { mutableStateOf(ItemTobeEdit.Name) }
    var editquantity by remember { mutableStateOf(ItemTobeEdit.Quantity.toString()) }

    Row(
        modifier = Modifier.padding(8.dp).background(Color.White)
    ) {
        Column {
            BasicTextField(value = editname, onValueChange = { editname = it })
            BasicTextField(value = editquantity, onValueChange = { editquantity = it })
        }
        Button(onClick = {
            oneditcomplete(editname, editquantity.toIntOrNull() ?: 1)
        }) {
            Text("Save")
        }
    }
}

@Composable
fun ShoppingListItem(
    item: Shoppingitem,
    oneditclick: () -> Unit,
    ondeleteclick: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .border(
                border = BorderStroke(2.dp, Color.Black),
                shape = RoundedCornerShape(20),
            )
    ) {
        Text(text = item.Name, modifier = Modifier.padding(8.dp))
        Text(text = "Qty:${item.Quantity}", modifier = Modifier.padding(8.dp))
        Row(modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = oneditclick) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = null)
            }
            IconButton(onClick = ondeleteclick) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = null)
            }
        }
    }
}
