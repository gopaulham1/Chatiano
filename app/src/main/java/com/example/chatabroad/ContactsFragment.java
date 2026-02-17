package com.example.chatabroad;

import android.content.DialogInterface;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.app.Fragment;
import android.support.v7.app.AlertDialog;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.mukesh.countrypicker.Country;
import com.mukesh.countrypicker.CountryPicker;
import com.mukesh.countrypicker.OnCountryPickerListener;
import com.nightonke.boommenu.BoomButtons.OnBMClickListener;
import com.nightonke.boommenu.BoomButtons.TextOutsideCircleButton;
import com.nightonke.boommenu.BoomMenuButton;
import com.nightonke.boommenu.Piece.PiecePlaceEnum;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class ContactsFragment extends Fragment implements OnCountryPickerListener {

    private RecyclerView myRecyclerView;
    private List<Contacts> lstContact;
    private LinkedHashSet<String> storeNumber;
    private String currentUserId;
    private boolean isJustCreated;
    private FloatingActionButton floatingActionButton;
    private BoomMenuButton bmb;
    private DatabaseReference rootRef, usersRef, anyoneRef, phoneRef;
    private CountryPicker countryPicker;
    private String[] position;


    public ContactsFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_contacts, container, false);
        myRecyclerView = v.findViewById(R.id.contacts_list);
        System.out.println("ONCREATE VIEW CALLED IN CONTACTS");
        countryPicker = new CountryPicker.Builder().with(getContext()).listener(this).build();
        lstContact = new ArrayList<>();
        ContactsFragmentAdapter contactsFragmentAdapter = new ContactsFragmentAdapter(getContext(), lstContact);
        myRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        myRecyclerView.setAdapter(contactsFragmentAdapter);
        floatingActionButton = v.findViewById(R.id.fab);
        rootRef = FirebaseDatabase.getInstance().getReference();
        usersRef = rootRef.child("Users");
        phoneRef = rootRef.child("Phone");
        usersRef.keepSynced(true);
        phoneRef.keepSynced(true);
        position = new String[2];
        System.out.println("Position 1 : "+position[0]+", and Position 2 : "+position[1]);
        rootRef.keepSynced(true);
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        currentUserId = mAuth.getCurrentUser().getUid();
        anyoneRef = rootRef.child("Anyone");
        bmb = v.findViewById(R.id.boom);
        initBoomMenu();
        position = new String[2];
        isJustCreated = true;
        setUserVisibleHint(true);
        return v;
    }

    public void setUserVisibleHint(boolean isVisibleToUser) {
        position = new String[2];
        position[0] = "a";
        position[1] = "x";

        super.setUserVisibleHint(isVisibleToUser);
        if (this.isVisible() && isVisibleToUser) {
            if (isJustCreated) {
                System.out.println("JUST CREATED CALLED IN CONTACTS " + isJustCreated);
                checkIfAnyone();
//                displayStuffNeeded();
                System.out.println("JUST CREATED CALLED IN AFTER CONTACTS " + isJustCreated);
            } else {
                System.out.println("STRAIGHT TO DATASNAPSHOT SORT STUFF OUT");
                sortOutStuff(lstContact);
            }
        }
    }

    private void initBoomMenu() {

        bmb.setPiecePlaceEnum(PiecePlaceEnum.Share);

        for (int i = 0; i < bmb.getButtonPlaceEnum().buttonNumber(); i++) {
            final TextOutsideCircleButton.Builder builder = new TextOutsideCircleButton.Builder();
            builder.normalColorRes(R.color.colorPrimary);
            if (i == 0) {
                builder.normalImageRes(R.drawable.ic_group_black_24dp).normalText("Contacts").listener(new OnBMClickListener() {
                            @Override
                            public void onBoomButtonClick(int index) {
                                whatTodo(0);
                            }
                        });

            } else if (i == 1) {
                builder.normalImageRes(R.drawable.ic_translate).normalText("Country").listener(new OnBMClickListener() {
                            @Override
                            public void onBoomButtonClick(int index) {
                                if (!position[0].equals("a")) {
                                    countryPicker.showDialog(getFragmentManager());
                                }
                            }
                        });

            } else if (i == 2) {
                builder.normalImageRes(R.drawable.ic_accessibility).normalText("Gender").listener(new OnBMClickListener() {
                            @Override
                            public void onBoomButtonClick(int index) {
                                final AlertDialog.Builder alertBuilder = new AlertDialog.Builder(getContext(), R.style.AlertDialog);
                                alertBuilder.setTitle("Gender");
                                alertBuilder.setPositiveButton("Female", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        builder.normalImageRes(R.drawable.tryf);
                                        dialog.dismiss();
                                            if (position[0].equals("b")) {
                                                position[0] = position[1];
                                                position[1] = "f";
                                                whatTodo(3);
                                            } else if (position[0].length() > 2) {
                                                position[1] = "f";
                                                whatTodo(3);
                                            } else {
                                                position[0] = "c";
                                                position[1] = "f";
                                                whatTodo(2);
                                            }
                                    }
                                });
                                alertBuilder.setNegativeButton("Male", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        builder.normalImageRes(R.drawable.trym);
                                        dialog.dismiss();
                                            if (position[0].equals("b")) {
                                                position[0] = position[1];
                                                position[1] = "m";
                                                whatTodo(3);
                                            } else if (position[0].length() > 2) {
                                                position[1] = "m";
                                                whatTodo(3);
                                            } else {
                                                position[0] = "c";
                                                position[1] = "m";
                                                whatTodo(2);
                                            }

                                    }
                                });
                                if (!position[0].equals("a")) {
                                    alertBuilder.show();
                                }
                            }
                        });

            } else {
                builder.normalImageRes(R.drawable.ic_language_black_24dp).normalText("Anyone").listener(new OnBMClickListener() {
                            @Override
                            public void onBoomButtonClick(int index) {
                                whatTodo(1);
                            }
                        });
            }
            bmb.addBuilder(builder);
        }
    }

    private void whatTodo(int positionNumber) {
            switch (positionNumber) {
                case 0:
                    position[0] = "a";
                    position[1] = "x";
                    lstContact.clear();
                    showContactsOnly();
                    break;
                case 1:
                    position[0] = "d";
                    position[1] = "x";
                    justAnyoneMethod(false);
                    break;
                case 2:
                    justAnyoneMethod(false);
                    break;
                case 3:
                    justCountryMethod(false);
                    break;
            }

    }

    private void justAnyoneMethod(final boolean repeatedCall) {
            lstContact.clear();
        sortOutStuff(lstContact);
        rootRef.child("Users").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull final DataSnapshot userDataSnapshot) {
                    String tempGenderString;
                    if ("x".equals(position[1])) {
                        if (repeatedCall) {
                            tempGenderString = "f";
                        } else {
                            tempGenderString = "m";
                        }
                    } else {
                        tempGenderString = position[1];
                    }

                    anyoneRef.child("Gender").child(tempGenderString).addChildEventListener(new ChildEventListener() {
                        @Override
                        public void onChildAdded(@NonNull DataSnapshot anyoneDataSnapshot, @Nullable String s) {
                            if (anyoneDataSnapshot.exists()) {
                                String profileImage = "z";
                                DataSnapshot userId = userDataSnapshot.child(anyoneDataSnapshot.getKey());
                                String name = String.valueOf(userId.child("name").getValue());
                                String phone = String.valueOf(userId.child("status").getValue());
                                String country = String.valueOf(userId.child("fixedCountry").getValue());
                                String uid = String.valueOf(userId.child("uid").getValue());

                                if (userId.hasChild("image2"))
                                    profileImage = String.valueOf(userId.child("image2").getValue());

                                lstContact.add(new Contacts(name, phone, profileImage, country, uid));
                                sortOutStuff(lstContact);
                            }
                        }

                        @Override
                        public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                        }

                        @Override
                        public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {
                        }

                        @Override
                        public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {
                        }
                    });

                    if (!repeatedCall && "x".equals(position[1])) justAnyoneMethod(true);
                }
                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {}
            });
    }

    private void justCountryMethod(final boolean repeatedCall) {
        lstContact.clear();
        sortOutStuff(lstContact);
        rootRef.child("Users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull final DataSnapshot userDataSnapshot) {
                String tempGenderString = "m";
                String tempCountryString;
                if ("b".equals(position[0])) {
                    tempCountryString = position[1];
                    if (repeatedCall)
                        tempGenderString = "f";
                } else {
                    tempCountryString = position[0];
                    tempGenderString = position[1];
                }

                System.out.println("THE TEMP COUNTRY IS "+ tempCountryString +" AND GENDER IS "+tempGenderString);

                anyoneRef.child(tempCountryString).child(tempGenderString).addChildEventListener(new ChildEventListener() {
                    @Override
                    public void onChildAdded(@NonNull DataSnapshot anyoneDataSnapshot, @Nullable String s) {
                        if (anyoneDataSnapshot.exists()) {
                            String profileImage = "z";
                            DataSnapshot userId = userDataSnapshot.child(anyoneDataSnapshot.getKey());
                            String name = String.valueOf(userId.child("name").getValue());
                            String phone = String.valueOf(userId.child("status").getValue());
                            String country = String.valueOf(userId.child("fixedCountry").getValue());
                            String uid = String.valueOf(userId.child("uid").getValue());

                            if (userId.hasChild("image2"))
                                profileImage = String.valueOf(userId.child("image2").getValue());

                            lstContact.add(new Contacts(name, phone, profileImage, country, uid));
                            sortOutStuff(lstContact);
                        }
                    }

                    @Override
                    public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
                    @Override
                    public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {}
                    @Override
                    public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                });

                if (!repeatedCall && "b".equals(position[0])) justCountryMethod(true);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    private void initRetrievingPhoneContacts() {
        lstContact.clear();
        storeNumber = new LinkedHashSet<>();
        GetContactsIntoArrayList();
        System.out.println(storeNumber);
        final ArrayList<String> number = new ArrayList<>(storeNumber);
        for (int a = 0; a<storeNumber.size(); a++) {
            final int x = a;
            rootRef.child("Phone").addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot phoneDataSnapshot) {
                    if (phoneDataSnapshot.hasChild(number.get(x))) {
                        final String contactUid = phoneDataSnapshot.child(number.get(x)).getValue().toString();

                        rootRef.child("Users").child(contactUid).addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot userDataSnapshot) {
                                String profileImage = "z";
                                String name = String.valueOf(userDataSnapshot.child("name").getValue());
                                String phone = String.valueOf(userDataSnapshot.child("status").getValue());
                                String uid = String.valueOf(userDataSnapshot.child("uid").getValue());

                                if (userDataSnapshot.hasChild("phone"))
                                    phone = String.valueOf(userDataSnapshot.child("phone").getValue());
                                if (userDataSnapshot.hasChild("image2"))
                                    profileImage = String.valueOf(userDataSnapshot.child("image2").getValue());

                                lstContact.add(new Contacts(name, phone, profileImage, uid));
                                sortOutStuff(lstContact);

                                rootRef.child("Contacts").child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot contactDataSnapshot) {
                                        if (!contactDataSnapshot.hasChild(contactUid)) {
                                            rootRef.child("Contacts").child(currentUserId).child(contactUid).setValue("");
                                        }
                                    }
                                    @Override
                                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                                });
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {}
                        });
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {}
            });
        }
    }

    private void GetContactsIntoArrayList() {
        Cursor cursor = getActivity().getContentResolver().query(ContactsContract.CommonDataKinds.Phone.CONTENT_URI, null,null, null, null);
        while (cursor.moveToNext()) {
            String number = (cursor.getString(cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER))).replace(" ","");
            storeNumber.add(number);
        }
        cursor.close();
    }

    private void checkIfAnyone() {
        rootRef.child("Users").child(currentUserId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.hasChild("Settings") && "y".equals(String.valueOf(dataSnapshot.child("Settings").child("anyone").getValue()))) {
                    whatTodo(1);
                    System.out.println("YES TO ANYONE CHOSEN");
                } else {
                    showContactsOnly();
                    bmb.setVisibility(View.GONE);
                    setFloatingActionBar();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {}
        });
    }

    private void setFloatingActionBar() {
        lstContact.clear();
        floatingActionButton.show();
        floatingActionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                initRetrievingPhoneContacts();
            }
        });
    }

    private void showContactsOnly() {
        lstContact.clear();
        usersRef.addValueEventListener(new ValueEventListener()  {
            @Override
            public void onDataChange(final @NonNull DataSnapshot userInfoDataSnapshot) {
                rootRef.child("Contacts").child(currentUserId).addChildEventListener(new ChildEventListener() {
                    @Override
                    public void onChildAdded(@NonNull DataSnapshot childDataSnapshot, @Nullable String s) {
                        DataSnapshot userKey = userInfoDataSnapshot.child(childDataSnapshot.getKey());
                        String profileImage = "z";
                        String name = String.valueOf(userKey.child("name").getValue());
                        String phone = String.valueOf(userKey.child("status").getValue());
                        String uid = String.valueOf(userKey.child("uid").getValue());

                        if (userKey.hasChild("phone"))
                            phone = String.valueOf(userKey.child("phone").getValue());
                        if (userKey.hasChild("image2"))
                            profileImage = String.valueOf(userKey.child("image2").getValue());

                        lstContact.add(new Contacts(name, phone, profileImage, uid));
                        sortOutStuff(lstContact);
                    }

                    @Override
                    public void onChildChanged(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
                    @Override
                    public void onChildRemoved(@NonNull DataSnapshot dataSnapshot) {}
                    @Override
                    public void onChildMoved(@NonNull DataSnapshot dataSnapshot, @Nullable String s) {}
                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {}
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
    }

    private void sortOutStuff(List<Contacts> contact) {
        ContactsFragmentAdapter contactsFragmentAdapter = new ContactsFragmentAdapter(getContext(), contact);
        myRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        myRecyclerView.setAdapter(contactsFragmentAdapter);
    }

    @Override
    public void onSelectCountry(Country country) {
        if (position[0].equals("c") || position[0].length()>2) {
            position[0] = country.getName();
        } else {
            position[0] = "b";
            position[1] = country.getName();
        }
        whatTodo(3);
    }
}